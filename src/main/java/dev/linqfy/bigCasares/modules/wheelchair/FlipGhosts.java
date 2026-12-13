package dev.linqfy.bigCasares.modules.wheelchair;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Team;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Durante el giro el cuerpo vanilla del jugador queda invisible, y a los invisibles del propio equipo de scoreboard el
 * cliente los dibuja como una silueta. Se apaga eso en su equipo mientras gira y después se deja como estaba.
 */
final class FlipGhosts {

    private final Set<Team> hidden = new HashSet<>();

    /** Cada tick, en el hilo principal, con los que están girando ahora. */
    void update(Set<UUID> flipping) {
        if (flipping.isEmpty() && hidden.isEmpty()) {
            return;
        }
        Set<Team> wanted = flipping.stream()
            .map(Bukkit::getPlayer)
            .filter(Objects::nonNull)
            .map(Player::getName)
            .flatMap(name -> Bukkit.getOnlinePlayers().stream()
                .map(Player::getScoreboard)
                .distinct()
                .map(scoreboard -> scoreboard.getEntryTeam(name)))
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        hidden.removeIf(team -> {
            if (wanted.contains(team)) {
                return false;
            }
            show(team, true);
            return true;
        });
        for (Team team : wanted) {
            if (team.canSeeFriendlyInvisibles()) {
                show(team, false);
                hidden.add(team);
            }
        }
    }

    private static void show(Team team, boolean visible) {
        try {
            team.setCanSeeFriendlyInvisibles(visible);
        } catch (IllegalStateException unregistered) {
            // el equipo se borró en medio del giro: no hay nada que devolver
        }
    }
}
