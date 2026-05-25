package dev.maximus.sigilum.world.circuit;

import dev.maximus.sigilum.api.sigil.CircuitSigilBehaviour;
import dev.maximus.sigilum.content.SigilumSigils;
import dev.maximus.sigilum.world.circuit.runtime.CircuitPath;
import dev.maximus.sigilum.world.circuit.runtime.CircuitRuntimeContext;
import dev.maximus.sigilum.world.circuit.runtime.SurfacePoint;
import dev.maximus.sigilum.world.circuit.sigil.SigilMatch;
import dev.maximus.sigilum.world.circuit.sigil.SigilPort;
import dev.maximus.sigilum.world.circuit.sigil.SigilRecognizer;
import dev.maximus.sigilum.world.circuit.sigil.SurfacePixelReader;
import net.minecraft.server.level.ServerLevel;

import java.util.*;

public final class CircuitPathSolver {
    private static final int MAX_SEARCH_PIXELS = 4096;
    private static final int MAX_COMPLETION_DEPTH = 12;

    private CircuitPathSolver() {
    }

    public static Optional<CircuitPath> findNextPath(
            ServerLevel level,
            SigilMatch origin,
            SigilPort outputPort,
            SigilMatch circuitStart
    ) {
        CircuitRuntimeContext context = new CircuitRuntimeContext(level);
        SurfacePixelReader reader = new SurfacePixelReader(level, origin.face(), origin.originBlock());

        Set<SurfacePoint> starts = adjacentConduits(reader, Set.of(outputPort));

        if (starts.isEmpty()) {
            return Optional.empty();
        }

        SearchResult search = flood(reader, starts);
        List<Candidate> candidates = discoverReachableSigils(level, context, reader, origin, search);

        CircuitPath best = null;

        for (Candidate candidate : candidates) {
            Optional<List<SurfacePoint>> path = shortestPathToAny(search.parents(), search.starts(), candidate.entryConduits());

            if (path.isEmpty()) {
                continue;
            }

            int completionCost = completionCost(level, context, candidate.match(), candidate.entryPort(), circuitStart, new HashSet<>(), 0);

            if (completionCost < 0) {
                continue;
            }

            int total = path.get().size() + completionCost;

            if (best == null || total < best.totalLoopCost()) {
                best = new CircuitPath(candidate.match(), candidate.entryPort(), path.get(), total);
            }
        }

        return Optional.ofNullable(best);
    }

    private static int completionCost(
            ServerLevel level,
            CircuitRuntimeContext context,
            SigilMatch current,
            SigilPort entryPort,
            SigilMatch circuitStart,
            Set<String> visited,
            int depth
    ) {
        if (depth > MAX_COMPLETION_DEPTH) {
            return -1;
        }

        if (sameSigil(current, circuitStart) && context.isInputPort(entryPort)) {
            return 0;
        }

        Optional<CircuitSigilBehaviour> behaviour = context.behaviour(current);

        if (behaviour.isEmpty()) {
            return -1;
        }

        List<SigilPort> outputs = behaviour.get().outputPorts(context, null, current, entryPort);

        int best = -1;

        for (SigilPort output : outputs) {
            String state = key(current) + "|" + output.surfaceX() + "|" + output.surfaceY();

            if (!visited.add(state)) {
                continue;
            }

            Optional<CircuitPath> next = findNextPath(level, current, output, circuitStart);

            if (next.isEmpty()) {
                visited.remove(state);
                continue;
            }

            int future = completionCost(level, context, next.get().target(), next.get().targetInput(), circuitStart, visited, depth + 1);

            if (future >= 0) {
                int cost = next.get().pixels().size() + future;

                if (best < 0 || cost < best) {
                    best = cost;
                }
            }

            visited.remove(state);
        }

        return best;
    }

    private static List<Candidate> discoverReachableSigils(
            ServerLevel level,
            CircuitRuntimeContext context,
            SurfacePixelReader reader,
            SigilMatch origin,
            SearchResult search
    ) {
        List<Candidate> result = new ArrayList<>();

        for (SurfacePoint point : search.visited()) {
            for (SurfacePoint candidatePoint : candidatesAround(point)) {
                GridHit hit = new GridHit(origin.face(), candidatePoint.x(), candidatePoint.y(), 0);

                for (CircuitSigilBehaviour behaviour : SigilumSigils.CIRCUIT) {
                    Optional<SigilMatch> match = SigilRecognizer.findAt(level, origin.originBlock(), hit, behaviour.pattern());

                    if (match.isEmpty()) {
                        continue;
                    }

                    if (sameSigil(match.get(), origin)) {
                        continue;
                    }

                    if (!behaviour.isValidMatch(context, match.get())) {
                        continue;
                    }

                    addEntryCandidates(context, reader, search, result, match.get(), behaviour);
                }
            }
        }

        return dedupe(result);
    }

    private static void addEntryCandidates(
            CircuitRuntimeContext context,
            SurfacePixelReader reader,
            SearchResult search,
            List<Candidate> result,
            SigilMatch match,
            CircuitSigilBehaviour behaviour
    ) {
        for (SigilPort port : match.ports()) {
            if (!context.isInputPort(port) && !context.isOutputPort(port)) {
                continue;
            }

            if (!behaviour.canReceivePacket(context, null, match, port)) {
                continue;
            }

            Set<SurfacePoint> adjacent = adjacentConduits(reader, Set.of(port));

            if (intersects(search.visited(), adjacent)) {
                result.add(new Candidate(match, port, adjacent));
            }
        }
    }

    private static Set<SurfacePoint> adjacentConduits(SurfacePixelReader reader, Set<SigilPort> ports) {
        Set<SurfacePoint> result = new HashSet<>();

        for (SigilPort port : ports) {
            SurfacePoint point = new SurfacePoint(port.surfaceX(), port.surfaceY());

            for (SurfacePoint neighbor : point.neighbors()) {
                if (CircuitRuntimeContext.CONDUIT.equals(reader.compoundAt(neighbor.x(), neighbor.y()))) {
                    result.add(neighbor);
                }
            }
        }

        return result;
    }

    private static SearchResult flood(SurfacePixelReader reader, Set<SurfacePoint> starts) {
        Queue<SurfacePoint> queue = new ArrayDeque<>(starts);
        Set<SurfacePoint> visited = new HashSet<>(starts);
        Map<SurfacePoint, SurfacePoint> parents = new HashMap<>();

        while (!queue.isEmpty() && visited.size() < MAX_SEARCH_PIXELS) {
            SurfacePoint point = queue.remove();

            for (SurfacePoint neighbor : point.neighbors()) {
                if (visited.contains(neighbor)) {
                    continue;
                }

                if (!CircuitRuntimeContext.CONDUIT.equals(reader.compoundAt(neighbor.x(), neighbor.y()))) {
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

    private static SurfacePoint[] candidatesAround(SurfacePoint point) {
        return new SurfacePoint[]{
                point,
                new SurfacePoint(point.x() + 1, point.y()),
                new SurfacePoint(point.x() - 1, point.y()),
                new SurfacePoint(point.x(), point.y() + 1),
                new SurfacePoint(point.x(), point.y() - 1)
        };
    }

    private static List<Candidate> dedupe(List<Candidate> input) {
        List<Candidate> result = new ArrayList<>();
        Set<String> seen = new HashSet<>();

        for (Candidate candidate : input) {
            String key = key(candidate.match()) + "|" + candidate.entryPort().surfaceX() + "|" + candidate.entryPort().surfaceY();

            if (seen.add(key)) {
                result.add(candidate);
            }
        }

        return result;
    }

    private static boolean intersects(Set<SurfacePoint> a, Set<SurfacePoint> b) {
        for (SurfacePoint point : b) {
            if (a.contains(point)) {
                return true;
            }
        }

        return false;
    }

    private static boolean sameSigil(SigilMatch a, SigilMatch b) {
        return key(a).equals(key(b));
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
            SigilPort entryPort,
            Set<SurfacePoint> entryConduits
    ) {
    }
}