package dev.maximus.sigilum.world.circuit;

import dev.maximus.sigilum.Sigilum;
import dev.maximus.sigilum.api.sigil.SigilBehaviour;
import dev.maximus.sigilum.content.SigilumSigils;
import dev.maximus.sigilum.content.sigil.functional.SizeChangeSigil;
import dev.maximus.sigilum.content.sigil.structure.InstabilityStabilizerSigil;
import dev.maximus.sigilum.content.sigil.structure.PressureDurationTransformerSigil;
import dev.maximus.sigilum.content.sigil.structure.PressureInverterSigil;
import dev.maximus.sigilum.world.circuit.runtime.CircuitRoute;
import dev.maximus.sigilum.world.circuit.runtime.CircuitStep;
import dev.maximus.sigilum.world.circuit.runtime.SurfacePoint;
import dev.maximus.sigilum.world.circuit.sigil.SigilMatch;
import dev.maximus.sigilum.world.circuit.sigil.SigilPort;
import dev.maximus.sigilum.world.circuit.sigil.SurfacePixelReader;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;

import java.util.*;

public final class SurfaceCircuitWalker {
    private static final int MAX_SEARCH_PIXELS = 4096;
    private static final int MAX_PROCESSORS = 16;

    private static final ResourceLocation CONDUIT = Sigilum.id("mana_conducting_fluid");
    private static final ResourceLocation INPUT = Sigilum.id("redstone");
    private static final ResourceLocation OUTPUT = Sigilum.id("ash");

    private SurfaceCircuitWalker() {
    }

    public static Optional<CircuitRoute> findSizeRoute(ServerLevel level, SigilMatch intake) {
        SurfacePixelReader reader = new SurfacePixelReader(level, intake.face(), intake.originBlock());

        Set<SurfacePoint> starts = adjacentConduits(reader, portsOf(intake, OUTPUT));
        Set<SurfacePoint> intakeReturns = adjacentConduits(reader, portsOf(intake, INPUT));

        if (starts.isEmpty() || intakeReturns.isEmpty()) {
            return Optional.empty();
        }

        return searchForward(
                level,
                reader,
                intake,
                starts,
                intakeReturns,
                new ArrayList<>(),
                new ArrayList<>(),
                new HashSet<>(),
                0
        );
    }

    private static Optional<CircuitRoute> searchForward(
            ServerLevel level,
            SurfacePixelReader reader,
            SigilMatch intake,
            Set<SurfacePoint> starts,
            Set<SurfacePoint> intakeReturns,
            List<SurfacePoint> pathSoFar,
            List<CircuitStep> stepsSoFar,
            Set<String> usedProcessors,
            int depth
    ) {
        if (depth > MAX_PROCESSORS) {
            return Optional.empty();
        }

        SearchResult search = floodConduits(reader, starts);

        Optional<TerminalCandidate> terminal = findReachableSizeSigil(level, intake, search);

        if (terminal.isPresent()) {
            SigilMatch size = terminal.get().match();
            List<SurfacePoint> pathToSize = append(pathSoFar, shortestPathToAny(search.parents(), search.starts(), terminal.get().entryConduits()).orElse(List.of()));

            Set<SurfacePoint> sizeOutputs = adjacentConduits(reader, portsOf(size, OUTPUT));
            SearchResult returnSearch = floodConduits(reader, sizeOutputs);
            Optional<List<SurfacePoint>> returnPath = shortestPathToAny(returnSearch.parents(), returnSearch.starts(), intakeReturns);

            if (returnPath.isEmpty()) {
                return Optional.empty();
            }

            List<CircuitStep> steps = new ArrayList<>(stepsSoFar);
            steps.add(new CircuitStep(size, SigilumSigils.SIZE_CHANGE, pathToSize.size(), false, true));

            return Optional.of(new CircuitRoute(
                    intake,
                    size,
                    pathToSize,
                    returnPath.get(),
                    steps
            ));
        }

        for (ProcessorCandidate processor : findReachableProcessors(level, intake, search, usedProcessors)) {
            Optional<List<SurfacePoint>> pathToProcessor = shortestPathToAny(
                    search.parents(),
                    search.starts(),
                    processor.entryConduits()
            );

            if (pathToProcessor.isEmpty()) {
                continue;
            }

            Set<SurfacePoint> exits = adjacentConduits(reader, portsOf(
                    processor.match(),
                    processor.reversed() ? INPUT : OUTPUT
            ));

            if (exits.isEmpty()) {
                continue;
            }

            String key = key(processor.match());
            Set<String> nextUsed = new HashSet<>(usedProcessors);
            nextUsed.add(key);

            List<SurfacePoint> nextPath = append(pathSoFar, pathToProcessor.get());

            List<CircuitStep> nextSteps = new ArrayList<>(stepsSoFar);
            nextSteps.add(new CircuitStep(
                    processor.match(),
                    processor.behaviour(),
                    nextPath.size(),
                    processor.reversed(),
                    false
            ));

            Optional<CircuitRoute> result = searchForward(
                    level,
                    reader,
                    intake,
                    exits,
                    intakeReturns,
                    nextPath,
                    nextSteps,
                    nextUsed,
                    depth + 1
            );

            if (result.isPresent()) {
                return result;
            }
        }

        return Optional.empty();
    }

    private static Optional<TerminalCandidate> findReachableSizeSigil(ServerLevel level, SigilMatch intake, SearchResult search) {
        for (SurfacePoint point : search.visited()) {
            Optional<SigilMatch> match = findSizeNear(level, intake, point);

            if (match.isEmpty()) {
                continue;
            }

            Set<SurfacePoint> inputs = adjacentConduits(
                    new SurfacePixelReader(level, intake.face(), intake.originBlock()),
                    portsOf(match.get(), INPUT)
            );

            if (intersects(search.visited(), inputs)) {
                return Optional.of(new TerminalCandidate(match.get(), inputs));
            }
        }

        return Optional.empty();
    }

    private static List<ProcessorCandidate> findReachableProcessors(
            ServerLevel level,
            SigilMatch intake,
            SearchResult search,
            Set<String> usedProcessors
    ) {
        List<ProcessorCandidate> result = new ArrayList<>();

        for (SurfacePoint point : search.visited()) {
            addProcessorCandidate(level, intake, search, usedProcessors, result, point,
                    PressureDurationTransformerSigil.findAt(level, intake.originBlock(), new GridHit(intake.face(), point.x(), point.y(), 0)).orElse(null),
                    SigilumSigils.PRESSURE_DURATION_TRANSFORMER
            );

            addProcessorCandidate(level, intake, search, usedProcessors, result, point,
                    PressureInverterSigil.findAt(level, intake.originBlock(), new GridHit(intake.face(), point.x(), point.y(), 0)).orElse(null),
                    SigilumSigils.PRESSURE_INVERTER
            );

            addProcessorCandidate(level, intake, search, usedProcessors, result, point,
                    InstabilityStabilizerSigil.findAt(level, intake.originBlock(), new GridHit(intake.face(), point.x(), point.y(), 0)).orElse(null),
                    SigilumSigils.INSTABILITY_STABILIZER
            );
        }

        return result;
    }

    private static void addProcessorCandidate(
            ServerLevel level,
            SigilMatch intake,
            SearchResult search,
            Set<String> usedProcessors,
            List<ProcessorCandidate> result,
            SurfacePoint point,
            SigilMatch match,
            SigilBehaviour behaviour
    ) {
        if (match == null || usedProcessors.contains(key(match))) {
            return;
        }

        Set<SurfacePoint> redstoneEntries = adjacentConduits(
                new SurfacePixelReader(level, intake.face(), intake.originBlock()),
                portsOf(match, INPUT)
        );

        Set<SurfacePoint> ashEntries = adjacentConduits(
                new SurfacePixelReader(level, intake.face(), intake.originBlock()),
                portsOf(match, OUTPUT)
        );

        if (intersects(search.visited(), redstoneEntries)) {
            result.add(new ProcessorCandidate(match, behaviour, redstoneEntries, false));
        }

        if (intersects(search.visited(), ashEntries)) {
            result.add(new ProcessorCandidate(match, behaviour, ashEntries, true));
        }
    }

    private static Optional<SigilMatch> findSizeNear(ServerLevel level, SigilMatch intake, SurfacePoint point) {
        for (SurfacePoint candidate : candidatesAround(point)) {
            Optional<SigilMatch> match = SizeChangeSigil.findAt(
                    level,
                    intake.originBlock(),
                    new GridHit(intake.face(), candidate.x(), candidate.y(), 0)
            );

            if (match.isPresent()) {
                return match;
            }
        }

        return Optional.empty();
    }

    private static SurfacePoint[] candidatesAround(SurfacePoint point) {
        return new SurfacePoint[]{
                point,
                new SurfacePoint(point.x() + 1, point.y()),
                new SurfacePoint(point.x() - 1, point.y()),
                new SurfacePoint(point.x(), point.y() + 1),
                new SurfacePoint(point.x(), point.y() - 1)
        };
    }

    private static Set<SigilPort> portsOf(SigilMatch match, ResourceLocation compound) {
        Set<SigilPort> result = new HashSet<>();

        for (SigilPort port : match.ports()) {
            if (compound.equals(port.compound())) {
                result.add(port);
            }
        }

        return result;
    }

    private static Set<SurfacePoint> adjacentConduits(SurfacePixelReader reader, Set<SigilPort> ports) {
        Set<SurfacePoint> result = new HashSet<>();

        for (SigilPort port : ports) {
            SurfacePoint point = new SurfacePoint(port.surfaceX(), port.surfaceY());

            for (SurfacePoint neighbor : point.neighbors()) {
                if (CONDUIT.equals(reader.compoundAt(neighbor.x(), neighbor.y()))) {
                    result.add(neighbor);
                }
            }
        }

        return result;
    }

    private static SearchResult floodConduits(SurfacePixelReader reader, Set<SurfacePoint> starts) {
        Queue<SurfacePoint> queue = new ArrayDeque<>(starts);
        Set<SurfacePoint> visited = new HashSet<>(starts);
        Map<SurfacePoint, SurfacePoint> parents = new HashMap<>();

        while (!queue.isEmpty() && visited.size() < MAX_SEARCH_PIXELS) {
            SurfacePoint point = queue.remove();

            for (SurfacePoint neighbor : point.neighbors()) {
                if (visited.contains(neighbor)) {
                    continue;
                }

                if (!CONDUIT.equals(reader.compoundAt(neighbor.x(), neighbor.y()))) {
                    continue;
                }

                parents.put(neighbor, point);
                visited.add(neighbor);
                queue.add(neighbor);
            }
        }

        return new SearchResult(starts, visited, parents);
    }

    private static Optional<List<SurfacePoint>> shortestPathToAny(
            Map<SurfacePoint, SurfacePoint> parents,
            Set<SurfacePoint> starts,
            Set<SurfacePoint> targets
    ) {
        SurfacePoint found = null;

        for (SurfacePoint target : targets) {
            if (starts.contains(target) || parents.containsKey(target)) {
                found = target;
                break;
            }
        }

        if (found == null) {
            return Optional.empty();
        }

        List<SurfacePoint> path = new ArrayList<>();
        SurfacePoint current = found;

        while (current != null) {
            path.add(current);

            if (starts.contains(current)) {
                break;
            }

            current = parents.get(current);
        }

        Collections.reverse(path);
        return Optional.of(path);
    }

    private static boolean intersects(Set<SurfacePoint> a, Set<SurfacePoint> b) {
        for (SurfacePoint point : b) {
            if (a.contains(point)) {
                return true;
            }
        }

        return false;
    }

    private static List<SurfacePoint> append(List<SurfacePoint> first, List<SurfacePoint> second) {
        List<SurfacePoint> result = new ArrayList<>(first);
        result.addAll(second);
        return result;
    }

    private static String key(SigilMatch match) {
        return match.sigilId() + "|" + match.face() + "|" + match.originBlock() + "|" + match.topLeftX() + "|" + match.topLeftY();
    }

    private record SearchResult(
            Set<SurfacePoint> starts,
            Set<SurfacePoint> visited,
            Map<SurfacePoint, SurfacePoint> parents
    ) {
    }

    private record ProcessorCandidate(
            SigilMatch match,
            SigilBehaviour behaviour,
            Set<SurfacePoint> entryConduits,
            boolean reversed
    ) {
    }

    private record TerminalCandidate(
            SigilMatch match,
            Set<SurfacePoint> entryConduits
    ) {
    }
}