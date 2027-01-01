package com.bocha.expandedcogs.client;

import com.bocha.expandedcogs.cog.CogMaterials;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;
import dev.engine_room.flywheel.api.model.IndexSequence;
import dev.engine_room.flywheel.api.model.Mesh;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.vertex.MutableVertexList;
import dev.engine_room.flywheel.lib.material.SimpleMaterial;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.model.SimpleModel;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector4fc;

import java.util.ArrayList;
import java.util.List;

public final class CogModels {
	private static final RendererReloadCache<Key, Model> MODELS = new RendererReloadCache<>(CogModels::create);

	private record Key(Item material, boolean large, boolean shaft) {
	}

	private CogModels() {
	}

	@Nullable
	public static Model withMaterial(BlockEntity blockEntity) {
		Item material = CogMaterials.get(blockEntity);
		if (material == null) {
			return null;
		}
		BlockState state = blockEntity.getBlockState();
		// the small cogwheel is the only one with its shaft in the same model
		return MODELS.get(new Key(material, ICogWheel.isLargeCog(state), AllBlocks.COGWHEEL.has(state)));
	}

	private static Model create(Key key) {
		ResourceLocation texture = CogTextures.prepare(key.material, key.large);
		TextureAtlasSprite original = CogTextures.getOriginal(key.large);
		List<Model.ConfiguredMesh> meshes = new ArrayList<>();
		for (Model.ConfiguredMesh wheel : Models.partial(CreateCogs.getWheel(key.large)).meshes()) {
			meshes.add(new Model.ConfiguredMesh(SimpleMaterial.builderOf(wheel.material()).texture(texture).build(),
					new OwnTextureMesh(wheel.mesh(), original)));
		}
		if (key.shaft) {
			meshes.addAll(Models.partial(AllPartialModels.COGWHEEL_SHAFT).meshes());
		}
		return new SimpleModel(meshes);
	}

	private record OwnTextureMesh(Mesh mesh, TextureAtlasSprite sprite) implements Mesh {
		@Override
		public void write(MutableVertexList vertices) {
			mesh.write(vertices);
			for (int i = 0; i < vertices.vertexCount(); i++) {
				vertices.u(i, (vertices.u(i) - sprite.getU0()) / (sprite.getU1() - sprite.getU0()));
				vertices.v(i, (vertices.v(i) - sprite.getV0()) / (sprite.getV1() - sprite.getV0()));
			}
		}

		@Override
		public int vertexCount() {
			return mesh.vertexCount();
		}

		@Override
		public IndexSequence indexSequence() {
			return mesh.indexSequence();
		}

		@Override
		public int indexCount() {
			return mesh.indexCount();
		}

		@Override
		public Vector4fc boundingSphere() {
			return mesh.boundingSphere();
		}
	}
}
