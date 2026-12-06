package com.insti.pasarrapido;

import java.util.function.BooleanSupplier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/**
 * Boton pequeno de las pantallas de contenedor. Se dibuja gris en reposo
 * y rojo cuando el modo "mover todo del tipo" esta armado.
 */
public class BotonModo extends ButtonWidget {
	private final BooleanSupplier armado;

	public BotonModo(int x, int y, Text texto, BooleanSupplier armado, PressAction onPress) {
		super(x, y, 16, 12, texto, onPress, ButtonWidget.DEFAULT_NARRATION_SUPPLIER);
		this.armado = armado;
	}

	@Override
	protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
		int fondo = this.armado.getAsBoolean() ? 0xFFCC2222 : 0xFF555555;
		int borde = this.isHovered() ? 0xFFFFFFFF : 0xFF222222;
		context.fill(getX(), getY(), getX() + this.width, getY() + this.height, fondo);
		// Borde de 1 px
		context.fill(getX(), getY(), getX() + this.width, getY() + 1, borde);
		context.fill(getX(), getY() + this.height - 1, getX() + this.width, getY() + this.height, borde);
		context.fill(getX(), getY(), getX() + 1, getY() + this.height, borde);
		context.fill(getX() + this.width - 1, getY(), getX() + this.width, getY() + this.height, borde);

		TextRenderer tr = MinecraftClient.getInstance().textRenderer;
		context.drawCenteredTextWithShadow(tr, getMessage(), getX() + this.width / 2, getY() + (this.height - 8) / 2, 0xFFFFFFFF);
	}
}
