package com.insti.pasarrapido.mixin;

import com.insti.pasarrapido.BotonModo;
import com.insti.pasarrapido.PasarRapidoMod;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.Selectable;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(HandledScreen.class)
public abstract class HandledScreenMixin {

	@Shadow protected ScreenHandler handler;
	@Shadow protected int x;
	@Shadow protected int y;
	@Shadow protected int backgroundWidth;
	@Shadow protected int titleY;
	@Shadow protected int playerInventoryTitleY;
	@Shadow protected abstract Slot getSlotAt(double x, double y);

	@Unique private boolean pasarrapido$armadoDesdeContenedor;
	@Unique private boolean pasarrapido$armadoDesdeJugador;

	@Inject(method = "init()V", at = @At("TAIL"))
	private void pasarrapido$botones(CallbackInfo ci) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null) {
			return;
		}
		boolean hayContenedor = false;
		for (Slot s : this.handler.slots) {
			if (s.inventory != client.player.getInventory()) {
				hayContenedor = true;
				break;
			}
		}
		if (!hayContenedor) {
			return; // Inventario del jugador a secas u otras pantallas: sin botones
		}

		// Boton de la zona del contenedor: baja todo un tipo al inventario
		((ScreenAccessor) this).pasarrapido$addDrawableChild(new BotonModo(this.x + this.backgroundWidth - 20, this.y + this.titleY - 3,
				Text.literal("v"), () -> pasarrapido$armadoDesdeContenedor, btn -> {
			pasarrapido$armadoDesdeContenedor = !pasarrapido$armadoDesdeContenedor;
			pasarrapido$armadoDesdeJugador = false;
		}));
		// Boton de la zona del inventario del jugador: sube todo un tipo al contenedor
		((ScreenAccessor) this).pasarrapido$addDrawableChild(new BotonModo(this.x + this.backgroundWidth - 20, this.y + this.playerInventoryTitleY - 3,
				Text.literal("^"), () -> pasarrapido$armadoDesdeJugador, btn -> {
			pasarrapido$armadoDesdeJugador = !pasarrapido$armadoDesdeJugador;
			pasarrapido$armadoDesdeContenedor = false;
		}));
	}

	@Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
	private void pasarrapido$click(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
		if (button != 0 || (!pasarrapido$armadoDesdeContenedor && !pasarrapido$armadoDesdeJugador)) {
			return;
		}
		boolean desdeContenedor = pasarrapido$armadoDesdeContenedor;
		pasarrapido$armadoDesdeContenedor = false;
		pasarrapido$armadoDesdeJugador = false;

		MinecraftClient client = MinecraftClient.getInstance();
		ClientPlayerEntity player = client.player;
		if (player == null || client.interactionManager == null) {
			cir.setReturnValue(true);
			return;
		}

		Slot slot = this.getSlotAt(mouseX, mouseY);
		if (slot == null || !slot.hasStack()) {
			cir.setReturnValue(true);
			return;
		}

		boolean ladoJugador = slot.inventory == player.getInventory();
		// Modo contenedor: hay que pulsar un objeto del contenedor. Modo jugador: del inventario.
		if (desdeContenedor == ladoJugador) {
			cir.setReturnValue(true);
			return;
		}

		ItemStack referencia = slot.getStack();
		List<Integer> ids = new ArrayList<>();
		for (Slot s : this.handler.slots) {
			if ((s.inventory == player.getInventory()) != ladoJugador) {
				continue;
			}
			if (!s.hasStack()) {
				continue;
			}
			if (ItemStack.areItemsAndComponentsEqual(referencia, s.getStack())) {
				ids.add(s.id);
			}
		}

		for (int id : ids) {
			client.interactionManager.clickSlot(this.handler.syncId, id, 0, SlotActionType.QUICK_MOVE, player);
		}
		PasarRapidoMod.LOGGER.info("[Pasar rapido] Movidos {} stacks del mismo tipo ({}).",
				ids.size(), desdeContenedor ? "contenedor -> inventario" : "inventario -> contenedor");
		cir.setReturnValue(true);
	}
}
