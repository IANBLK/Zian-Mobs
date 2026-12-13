package com.ianblk.zianmobs;
import java.util.*;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/** Four-piece GeckoLib armor at netherite level; not craftable, it comes from dungeon drops. */
public final class AnglerfishArmor {
 private static final DeferredRegister<ArmorMaterial> MATERIALS=DeferredRegister.create(Registries.ARMOR_MATERIAL,"zianmobs");
 private static final DeferredRegister.Items ITEMS=DeferredRegister.createItems("zianmobs");
 public static final Map<String,DeferredItem<Item>> PIECES=new LinkedHashMap<>();
 /* Same numbers as netherite; the vanilla layer is never drawn because GeckoLib replaces it, so no layer texture is shipped. */
 private static final Holder<ArmorMaterial> MATERIAL=MATERIALS.register("anglerfish",()->new ArmorMaterial(Map.of(ArmorItem.Type.HELMET,3,ArmorItem.Type.CHESTPLATE,8,ArmorItem.Type.LEGGINGS,6,ArmorItem.Type.BOOTS,3,ArmorItem.Type.BODY,11),15,SoundEvents.ARMOR_EQUIP_NETHERITE,()->Ingredient.of(Items.NETHERITE_INGOT),List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("zianmobs","anglerfish"))),3,.1f));
 static{
  for(var type:List.of(ArmorItem.Type.HELMET,ArmorItem.Type.CHESTPLATE,ArmorItem.Type.LEGGINGS,ArmorItem.Type.BOOTS)){String id="anglerfish_"+type.getName();PIECES.put(id,ITEMS.register(id,()->new Piece(type,new Item.Properties().fireResistant().durability(type.getDurability(37)).component(DataComponents.ITEM_NAME,Component.translatable("item.zianmobs."+id).withStyle(ChatFormatting.DARK_AQUA)).component(DataComponents.LORE,new ItemLore(List.of(Component.translatableWithFallback("lore.zianmobs.collection.nightfall","✧ Reliquias del Crepúsculo").withStyle(ChatFormatting.DARK_AQUA),Component.translatableWithFallback("lore.zianmobs.anglerfish.armor","Su luz atrae lo que acecha en lo hondo.").withStyle(ChatFormatting.GRAY)))))));}
 }
 public static void register(IEventBus bus){MATERIALS.register(bus);ITEMS.register(bus);}
 public static final class Piece extends ArmorItem implements GeoItem {
  private final AnimatableInstanceCache cache=GeckoLibUtil.createInstanceCache(this);
  Piece(ArmorItem.Type type,Properties properties){super(MATERIAL,type,properties);}
  @Override public void createGeoRenderer(Consumer<GeoRenderProvider> consumer){consumer.accept(new GeoRenderProvider(){private com.ianblk.zianmobs.client.AnglerfishArmorRenderer renderer;@Override public <T extends LivingEntity> HumanoidModel<?> getGeoArmorRenderer(T entity,ItemStack stack,EquipmentSlot slot,HumanoidModel<T> original){if(renderer==null)renderer=new com.ianblk.zianmobs.client.AnglerfishArmorRenderer();return renderer;}});}
  @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers){}
  @Override public AnimatableInstanceCache getAnimatableInstanceCache(){return cache;}
 }
}
