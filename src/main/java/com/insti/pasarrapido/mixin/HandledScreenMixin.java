package com.insti.pasarrapido.mixin;

import com.insti.pasarrapido.BotonModo;
import com.insti.pasarrapido.PasarRapidoMod;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.Generic3x3ContainerScreenHandler;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.HopperScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ShulkerBoxScreenHandler;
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
	@Unique private BotonModo pasarrapido$btnV;
	@Unique private BotonModo pasarrapido$btnS;

	/** Solo contenedores de verdad: cofres, barriles, cofre de Ender, shulker, tolva, dispensador/soltador. */
	@Unique
	private boolean pasarrapido$esContenedor() {
		return this.handler instanceof GenericContainerScreenHandler
				|| this.handler instanceof ShulkerBoxScreenHandler
				|| this.handler instanceof HopperScreenHandler
				|| this.handler instanceof Generic3x3ContainerScreenHandler;
	}

	@Inject(method = "init()V", at = @At("TAIL"))
	private void pasarrapido$botones(CallbackInfo ci) {
		if (!pasarrapido$esContenedor()) {
			return;
		}
		pasarrapido$btnV = new BotonModo(0, 0, true,
				() -> pasarrapido$armadoDesdeContenedor, btn -> {
			pasarrapido$armadoDesdeContenedor = !pasarrapido$armadoDesdeContenedor;
			pasarrapido$armadoDesdeJugador = false;
		});
		pasarrapido$btnS = new BotonModo(0, 0, false,
				() -> pasarrapido$armadoDesdeJugador, btn -> {
			pasarrapido$armadoDesdeJugador = !pasarrapido$armadoDesdeJugador;
			pasarrapido$armadoDesdeContenedor = false;
		});
		((ScreenAccessor) this).pasarrapido$addDrawableChild(pasarrapido$btnV);
		((ScreenAccessor) this).pasarrapido$addDrawableChild(pasarrapido$btnS);
		pasarrapido$colocar();
	}

	@Inject(method = "render", at = @At("HEAD"))
	private void pasarrapido$reposicionar(net.minecraft.client.gui.DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
		pasarrapido$colocar();
	}

	/**
	 * Coloca cada boton en su fila, a la izquierda del boton mas a la izquierda
	 * que encuentre de otros mods (ordenar, H...) en esa misma fila. Si no hay
	 * ninguno, lo alinea a la derecha. Se recalcula en cada frame, asi no importa
	 * en que orden se hayan anadido los botones de otros mods.
	 */
	@Unique
	private void pasarrapido$colocar() {
		if (pasarrapido$btnV == null || pasarrapido$btnS == null) {
			return;
		}
		pasarrapido$colocarEnFila(pasarrapido$btnV, this.y + this.titleY - 2);
		pasarrapido$colocarEnFila(pasarrapido$btnS, this.y + this.playerInventoryTitleY - 2);
	}

	@Unique
	private void pasarrapido$colocarEnFila(BotonModo boton, int filaY) {
		ClickableWidget vecino = null;
		for (Element e : ((Screen) (Object) this).children()) {
			if (!(e instanceof ClickableWidget w) || w == pasarrapido$btnV || w == pasarrapido$btnS) {
				continue;
			}
			if (w.getWidth() > 24 || w.getHeight() > 24) {
				continue; // ignorar campos de texto y cosas grandes
			}
			int centroY = w.getY() + w.getHeight() / 2;
			if (Math.abs(centroY - (filaY + 6)) > 7) {
				continue; // otra fila
			}
			if (w.getX() < this.x + this.backgroundWidth / 2) {
				continue; // solo la mitad derecha
			}
			if (vecino == null || w.getX() < vecino.getX()) {
				vecino = w;
			}
		}
		if (vecino != null) {
			// Mismo tamano y altura que el boton del otro mod, pegado a su izquierda
			boton.ponerTamano(vecino.getWidth(), vecino.getHeight());
			boton.setX(vecino.getX() - vecino.getWidth() - 2);
			boton.setY(vecino.getY());
		} else {
			boton.ponerTamano(12, 12);
			boton.setX(this.x + this.backgroundWidth - 16);
			boton.setY(filaY);
		}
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
