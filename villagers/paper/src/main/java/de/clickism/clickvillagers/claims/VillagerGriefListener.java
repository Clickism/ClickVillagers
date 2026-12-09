package de.clickism.clickvillagers.claims;

import de.clickism.clickvillagers.entity.VillagerPicker;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;

import static de.clickism.clickvillagers.ClickVillagersConfig.*;

public class VillagerGriefListener implements Listener {
    private final VillagerClaimer claimer;

    public VillagerGriefListener(VillagerClaimer claimer) {
        this.claimer = claimer;
    }

    @EventHandler(ignoreCancelled = true)
    public void on(EntityDamageEvent event) {
        var entity = event.getEntity();
        if (!VillagerPicker.isSupportedEntity(entity)) return;
        if (!claimer.isClaimed(entity)) {
            return; // Ignore unclaimed villagers
        }

        // Check config
        var type = event.getEntityType();
        if (type == EntityType.VILLAGER && CLAIMED_DAMAGE.get()) {
            return; // Allow damage to claimed villagers
        }
        if (type == EntityType.ZOMBIE_VILLAGER && !CLAIMED_ZOMBIES_PASSIVE.get()) {
            return; // Allow damage claimed zombies if not passive
        }

        // Check if not immune to kill command
        if (event.getCause() == EntityDamageEvent.DamageCause.KILL
            && !CLAIMED_IMMUNE_KILL_COMMAND.get()) {
            return; // Allow kill command if not immune
        }

        // Cancel damage
        event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void on(EntityDamageByEntityEvent event) {
        if (!CLAIMED_ZOMBIES_PASSIVE.get()) {
            return; // Allow damage from claimed zombies if not passive
        }
        var attacker = event.getDamager();
        if (attacker.getType() != EntityType.ZOMBIE_VILLAGER) {
            return;
        }

        if (!claimer.isClaimed(attacker)) {
            return; // Ignore unclaimed zombies
        }

        // Cancel damage from claimed zombies if passive
        event.setCancelled(true);
    }
}
