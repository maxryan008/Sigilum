package dev.maximus.sigilum.world.circuit;

import dev.maximus.sigilum.Sigilum;
import dev.maximus.sigilum.content.sigil.SizeChangeSigil;
import dev.maximus.sigilum.world.circuit.runtime.CircuitRoute;
import dev.maximus.sigilum.world.circuit.runtime.SurfacePoint;
import dev.maximus.sigilum.world.circuit.sigil.SigilMatch;
import dev.maximus.sigilum.world.circuit.sigil.SigilPort;
import dev.maximus.sigilum.world.circuit.sigil.SurfacePixelReader;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;

import java.util.*;

public final class SurfaceCircuitWalker {
    private static final int MAX_SEARCH_PIXELS = 4096;

    private static final ResourceLocation CONDUIT = Sigilum.id("mana_conducting_fluid");
    private static final ResourceLocation INPUT = Sigilum.id("redstone");
    private static final ResourceLocation OUTPUT = Sigilum.id("ash");

    private SurfaceCircuitWalker() {
    }

    public static Optional<CircuitRoute> findSizeRoute(ServerLevel level, SigilMatch intake) {
        SurfacePixelReader reader = new SurfacePixelReader(level, intake.face(), intake.originBlock());

        Set<SurfacePoint> intakeOutputStarts = adjacentConduits(reader, portsOf(intake, OUTPUT));

        if (intakeOutputStarts.isEmpty()) {
            return Optional.empty();
        }

        SearchResult firstSearch = floodConduits(reader, intakeOutputStarts);

        for (SurfacePoint point : firstSearch.visited()) {
            Optional<SigilMatch> maybeSize = findSizeNear(level, intake, point);

            if (maybeSize.isEmpty()) {
                continue;
            }

            SigilMatch size = maybeSize.get();

            Set<SurfacePoint> sizeInputs = adjacentConduits(reader, portsOf(size, INPUT));
            Set<SurfacePoint> sizeOutputs = adjacentConduits(reader, portsOf(size, OUTPUT));
            Set<SurfacePoint> intakeInputs = adjacentConduits(reader, portsOf(intake, INPUT));

            if (sizeInputs.isEmpty() || sizeOutputs.isEmpty() || intakeInputs.isEmpty()) {
                continue;
            }

            Optional<List<SurfacePoint>> intakeToSize = shortestPathToAny(firstSearch.parents(), firstSearch.starts(), sizeInputs);

            if (intakeToSize.isEmpty()) {
                continue;
            }

            SearchResult returnSearch = floodConduits(reader, sizeOutputs);
            Optional<List<SurfacePoint>> sizeToIntake = shortestPathToAny(returnSearch.parents(), returnSearch.starts(), intakeInputs);

            if (sizeToIntake.isEmpty()) {
                continue;
            }

            return Optional.of(new CircuitRoute(intake, size, intakeToSize.get(), sizeToIntake.get()));
        }

        return Optional.empty();
    }

    private static Optional<SigilMatch> findSizeNear(ServerLevel level, SigilMatch intake, SurfacePoint point) {
        for (SurfacePoint candidate : point.neighbors()) {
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

    private record SearchResult(
            Set<SurfacePoint> starts,
            Set<SurfacePoint> visited,
            Map<SurfacePoint, SurfacePoint> parents
    ) {
    }
}