package com.uxplima.eggs.adapter.inbound.listener;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;

import com.uxplima.eggs.adapter.inbound.EggPresenter;
import com.uxplima.eggs.application.FindEgg;
import com.uxplima.eggs.application.port.EggPlacements;
import com.uxplima.eggs.domain.EggPlacement;
import com.uxplima.eggs.domain.EggPosition;

public final class EggClickListener implements Listener {

    private final EggPlacements placements;
    private final FindEgg findEgg;
    private final EggPresenter presenter;

    public EggClickListener(EggPlacements placements, FindEgg findEgg, EggPresenter presenter) {
        this.placements = Objects.requireNonNull(placements, "placements");
        this.findEgg = Objects.requireNonNull(findEgg, "findEgg");
        this.presenter = Objects.requireNonNull(presenter, "presenter");
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK && event.getAction() != Action.LEFT_CLICK_BLOCK) {
            return;
        }
        Block block = event.getClickedBlock();
        if (block == null) {
            return;
        }

        Optional<EggPlacement> placement =
                placements.at(new EggPosition(block.getWorld().getName(), block.getX(), block.getY(), block.getZ()));
        if (placement.isEmpty()) {
            return;
        }

        event.setCancelled(true);
        Player player = event.getPlayer();
        presenter.show(player, findEgg.run(player.getUniqueId(), placement.get(), Instant.now()));
    }
}
