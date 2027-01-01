package com.bocha.expandedcogs.cog;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.EventHooks;

public final class Protection {
	private Protection() {
	}

	// claims can allow clicking but not building, so ask as if placing
	public static boolean canBuild(Level level, BlockPos pos, Player player) {
		return !EventHooks.onBlockPlace(player, BlockSnapshot.create(level.dimension(), level, pos), Direction.UP);
	}
}
