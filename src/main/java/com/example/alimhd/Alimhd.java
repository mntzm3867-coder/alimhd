package com.example.alimhd;


import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Tier;

public class Alimhd implements ModInitializer {

	public static final String MOD_ID = "alimhd";

	// ---- الميزة المولدة تلقائياً ----
	// الوصف: معول يكسر 3 بلوكات 
	// النمط: أداة (معول، درجة ماسي) — عند التكسير: تنفيذ الأمر /fill ~ ~ ~ ~2 ~ ~ air destroy عند موقع اللاعب + التأثير: بدون

	public static class PICKAXETool extends PickaxeItem {
		public PICKAXETool(Tier tier, Item.Properties properties) {
			super(tier, properties);
		}
		@Override
		public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
			if (!miner.level().isClientSide()) {
				if (miner instanceof ServerPlayer sp) {
					sp.level().getServer().getCommands().performPrefixedCommand(
							sp.createCommandSourceStack().withPermission(2), "fill ~ ~ ~ ~2 ~ ~ air destroy");
				}
			}
			return super.mineBlock(stack, level, state, pos, miner);
		}
	}

	public static final Item PICKAXE_ITEM = Registry.register(BuiltInRegistries.ITEM,
			id("pickaxe"),
			new PICKAXETool(Tiers.DIAMOND, new Item.Properties()
					.attributes(DiggerItem.createAttributes(Tiers.DIAMOND, 1.0F, -2.8F))));

	@Override
	public void onInitialize() {
		// إضافة العنصر/البلوك إلى تبويب الإبداع
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
				.register(entries -> entries.accept(PICKAXE_ITEM));
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
