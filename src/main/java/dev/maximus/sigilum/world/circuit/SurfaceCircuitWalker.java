package dev.maximus.sigilum.world.circuit;

import dev.maximus.sigilum.Sigilum;
import dev.maximus.sigilum.api.sigil.SigilBehaviour;
import dev.maximus.sigilum.content.SigilumSigils;
import dev.maximus.sigilum.content.sigil.functional.SizeChangeSigil;
import dev.maximus.sigilum.content.sigil.structure.*;
import dev.maximus.sigilum.world.circuit.runtime.CircuitEdge;
import dev.maximus.sigilum.world.circuit.runtime.CircuitNetwork;
import dev.maximus.sigilum.world.circuit.runtime.CircuitNode;
import dev.maximus.sigilum.world.circuit.runtime.SurfacePoint;
import dev.maximus.sigilum.world.circuit.sigil.SigilMatch;
import dev.maximus.sigilum.world.circuit.sigil.SigilPort;
import dev.maximus.sigilum.world.circuit.sigil.SurfacePixelReader;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;

public final class SurfaceCircuitWalker {
    private static final int MAX_SEARCH_PIXELS = 4096;
    private static final int MAX_NODES = 64;

    private static final ResourceLocation CONDUIT = Sigilum.id("mana_conducting_fluid");
    private static final ResourceLocation INPUT = Sigilum.id("redstone");
    private static final ResourceLocation OUTPUT = Sigilum.id("ash");

    private SurfaceCircuitWalker() {
    }

    public static Optional<CircuitNetwork> findCircuit(ServerLevel level, SigilMatch intake) {
        SurfacePixelReader reader = new SurfacePixelReader(level, intake.face(), intake.originBlock());

        CircuitNetwork network = new CircuitNetwork();
        Map<String, CircuitNode> nodesByKey = new HashMap<>();

        CircuitNode intakeNode = addNode(network, nodesByKey, intake, SigilumSigils.MANA_INTAKE);
        network.setIntakeNodeId(intakeNode.id());

        Queue<CircuitNode> queue = new ArrayDeque<>();
        queue.add(intakeNode);

        Set<Integer> expanded = new HashSet<>();
        boolean closed = false;

        while (!queue.isEmpty() && network.nodes().size() < MAX_NODES) {
            CircuitNode source = queue.remove();

            if (!expanded.add(source.id())) {
                continue;
            }

            Set<SurfacePoint> starts = adjacentConduits(reader, portsOf(source.match(), OUTPUT));

            if (starts.isEmpty()) {
                continue;
            }

            SearchResult search = floodConduits(reader, starts);
            List<Candidate> candidates = findReachableCandidates(level, reader, intake, source, search);

            for (Candidate candidate : candidates) {
                CircuitNode target;

                if (candidate.isIntakeReturn()) {
                    target = intakeNode;
                    closed = true;
                } else {
                    target = addNode(network, nodesByKey, candidate.match(), candidate.behaviour());
                }

                Optional<List<SurfacePoint>> path = shortestPathToAny(
                        search.parents(),
                        search.starts(),
                        candidate.entryConduits()
                );

                if (path.isEmpty()) {
                    continue;
                }

                network.addEdge(new CircuitEdge(
                        source.id(),
                        target.id(),
                        path.get(),
                        candidate.reversed()
                ));

                if (!candidate.isIntakeReturn()) {
                    queue.add(target);
                }
            }
        }

        return closed ? Optional.of(network) : Optional.empty();
    }

    private static List<Candidate> findReachableCandidates(
            ServerLevel level,
            SurfacePixelReader reader,
            SigilMatch intake,
            CircuitNode source,
            SearchResult search
    ) {
        List<Candidate> result = new ArrayList<>();

        Set<SurfacePoint> intakeInputs = adjacentConduits(reader, portsOf(intake, INPUT));

        if (intersects(search.visited(), intakeInputs)) {
            result.add(Candidate.intakeReturn(intakeInputs));
        }

        for (SurfacePoint point : search.visited()) {
            addCandidate(level, reader, intake, source, search, result,
                    SizeChangeSigil.findAt(level, intake.originBlock(), new GridHit(intake.face(), point.x(), point.y(), 0)).orElse(null),
                    SigilumSigils.SIZE_CHANGE
            );

            addCandidate(level, reader, intake, source, search, result,
                    PressureDurationTransformerSigil.findAt(level, intake.originBlock(), new GridHit(intake.face(), point.x(), point.y(), 0)).orElse(null),
                    SigilumSigils.PRESSURE_DURATION_TRANSFORMER
            );

            addCandidate(level, reader, intake, source, search, result,
                    PressureInverterSigil.findAt(level, intake.originBlock(), new GridHit(intake.face(), point.x(), point.y(), 0)).orElse(null),
                    SigilumSigils.PRESSURE_INVERTER
            );

            addCandidate(level, reader, intake, source, search, result,
                    InstabilityStabilizerSigil.findAt(level, intake.originBlock(), new GridHit(intake.face(), point.x(), point.y(), 0)).orElse(null),
                    SigilumSigils.INSTABILITY_STABILIZER
            );

            addCandidate(level, reader, intake, source, search, result,
                    SplitterSigil.findAt(level, intake.originBlock(), new GridHit(intake.face(), point.x(), point.y(), 0)).orElse(null),
                    SigilumSigils.SPLITTER
            );

            addCandidate(level, reader, intake, source, search, result,
                    MergerSigil.findAt(level, intake.originBlock(), new GridHit(intake.face(), point.x(), point.y(), 0)).orElse(null),
                    SigilumSigils.MERGER
            );
        }

        return dedupeCandidates(result);
    }

    private static void addCandidate(
            ServerLevel level,
            SurfacePixelReader reader,
            SigilMatch intake,
            CircuitNode source,
            SearchResult search,
            List<Candidate> result,
            SigilMatch match,
            SigilBehaviour behaviour
    ) {
        if (match == null) {
            return;
        }

        if (key(match).equals(key(source.match()))) {
            return;
        }

        Set<SurfacePoint> redstoneEntries = adjacentConduits(reader, portsOf(match, INPUT));
        Set<SurfacePoint> ashEntries = adjacentConduits(reader, portsOf(match, OUTPUT));

        if (intersects(search.visited(), redstoneEntries)) {
            result.add(new Candidate(match, behaviour, redstoneEntries, false, false));
        }

        if (intersects(search.visited(), ashEntries)) {
            result.add(new Candidate(match, behaviour, ashEntries, true, false));
        }
    }

    private static List<Candidate> dedupeCandidates(List<Candidate> candidates) {
        List<Candidate> result = new ArrayList<>();
        Set<String> seen = new HashSet<>();

        for (Candidate candidate : candidates) {
            String key = candidate.isIntakeReturn()
                    ? "intake_return"
                    : key(candidate.match()) + "|" + candidate.reversed();

            if (seen.add(key)) {
                result.add(candidate);
            }
        }

        return result;
    }

    private static CircuitNode addNode(
            CircuitNetwork network,
            Map<String, CircuitNode> nodesByKey,
            SigilMatch match,
            SigilBehaviour behaviour
    ) {
        String key = key(match);

        if (nodesByKey.containsKey(key)) {
            return nodesByKey.get(key);
        }

        CircuitNode node = network.addNode(new CircuitNetwork.SigilumNodeFactory(match, behaviour));
        nodesByKey.put(key, node);
        return node;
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

    private static String key(SigilMatch match) {
        return match.sigilId() + "|" + match.face() + "|" + match.originBlock() + "|" + match.topLeftX() + "|" + match.topLeftY();
    }

    private record SearchResult(
            Set<SurfacePoint> starts,
            Set<SurfacePoint> visited,
            Map<SurfacePoint, SurfacePoint> parents
    ) {
    }

    private record Candidate(
            SigilMatch match,
            SigilBehaviour behaviour,
            Set<SurfacePoint> entryConduits,
            boolean reversed,
            boolean isIntakeReturn
    ) {
        static Candidate intakeReturn(Set<SurfacePoint> entryConduits) {
            return new Candidate(null, null, entryConduits, false, true);
        }
    }
}