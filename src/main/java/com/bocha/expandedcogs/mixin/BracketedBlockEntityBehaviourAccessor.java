package com.bocha.expandedcogs.mixin;

import com.simibubi.create.content.decoration.bracket.BracketedBlockEntityBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BracketedBlockEntityBehaviour.class)
public interface BracketedBlockEntityBehaviourAccessor {
	@Accessor("bracket")
	void expanded_cogs$setBracket(@Nullable BlockState bracket);
}
