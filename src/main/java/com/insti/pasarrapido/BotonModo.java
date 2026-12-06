package com.insti.pasarrapido;

import java.util.function.BooleanSupplier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/**
 * Boton pequeno cuadrado, mismo tamano y aspecto que los de otros mods
 * de inventario (12x12, gris claro, borde fino). Se pone rojo en modo armado.
 */
public class BotonModo extends ButtonWidget {
	private final BooleanSupplier armado;

	public BotonModo(int x, int y, Text texto, BooleanSupplier armado, PressAction onPress) {
		super(x, y, 12, 12, texto, onPress, ButtonWidget.DEFAULT_NARRATION_SUPPLIER);
		this.armado = armado;
	}

	@Override
	protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
		boolean activo = this.armado.getAsBoolean();
		int fondo = activo ? 0xFFCC2222 : 0xFFC6C6C6;
		int borde = this.isHovered() ? 0xFFFFFFFF : 0xFF373737;
		int tinta = activo ? 0xFFFFFFFF : 0xFF3F3F3F;

		context.fill(getX(), getY(), getX() + this.width, getY() + this.height, fondo);
		context.fill(getX(), getY(), getX() + this.width, getY() + 1, borde);
		context.fill(getX(), getY() + this.height - 1, getX() + this.width, getY() + this.height, borde);
		context.fill(getX(), getY(), getX() + 1, getY() + this.height, borde);
		context.fill(getX() + this.width - 1, getY(), getX() + this.width, getY() + this.height, borde);

		TextRenderer tr = MinecraftClient.getInstance().textRenderer;
		context.drawCenteredTextWithShadow(tr, getMessage(), getX() + this.width / 2, getY() + 2, tinta);
	}
}
