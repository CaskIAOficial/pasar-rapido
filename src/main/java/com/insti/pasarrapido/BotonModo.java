package com.insti.pasarrapido;

import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/**
 * Boton cuadrado con el mismo aspecto que los de otros mods de inventario:
 * marco oscuro, cara clara con relieve (luz arriba-izquierda, sombra
 * abajo-derecha) e icono de flecha dibujado por pixeles. El tamano se copia
 * en tiempo de ejecucion del boton vecino del otro mod. Rojo al armar.
 */
public class BotonModo extends ButtonWidget {
	private static final String[] FLECHA_ABAJO = {
		"..##...",
		"..##...",
		"..##...",
		".####..",
		"..###..",
		"...#..."
	};
	private static final String[] FLECHA_ARRIBA = {
		"...#...",
		"..###..",
		".####..",
		"..##...",
		"..##...",
		"..##..."
	};

	private final BooleanSupplier armado;
	private final boolean haciaAbajo;

	public BotonModo(int x, int y, boolean haciaAbajo, BooleanSupplier armado, PressAction onPress) {
		super(x, y, 12, 12, Text.empty(), onPress, ButtonWidget.DEFAULT_NARRATION_SUPPLIER);
		this.armado = armado;
		this.haciaAbajo = haciaAbajo;
	}

	/** Ajusta el tamano (los campos son protected en ClickableWidget). */
	public void ponerTamano(int ancho, int alto) {
		this.width = ancho;
		this.height = alto;
	}

	@Override
	protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
		boolean activo = this.armado.getAsBoolean();
		int x0 = getX();
		int y0 = getY();
		int w = this.width;
		int h = this.height;

		int borde = 0xFF222222;
		int cara = activo ? 0xFFCC2222 : (this.isHovered() ? 0xFFFFFFFF : 0xFFE0E0E0);
		int luz = activo ? 0xFFFF7777 : 0xFFFFFFFF;
		int sombra = activo ? 0xFF7A1515 : 0xFF888888;
		int tinta = activo ? 0xFFFFFFFF : 0xFF3F3F3F;

		context.fill(x0, y0, x0 + w, y0 + h, borde);
		context.fill(x0 + 1, y0 + 1, x0 + w - 1, y0 + h - 1, cara);
		context.fill(x0 + 1, y0 + 1, x0 + w - 1, y0 + 2, luz);
		context.fill(x0 + 1, y0 + 1, x0 + 2, y0 + h - 1, luz);
		context.fill(x0 + 1, y0 + h - 2, x0 + w - 1, y0 + h - 1, sombra);
		context.fill(x0 + w - 2, y0 + 1, x0 + w - 1, y0 + h - 1, sombra);

		String[] f = this.haciaAbajo ? FLECHA_ABAJO : FLECHA_ARRIBA;
		int fw = f[0].length();
		int fh = f.length;
		int ix = x0 + (w - fw) / 2;
		int iy = y0 + (h - fh) / 2;
		for (int r = 0; r < fh; r++) {
			String fila = f[r];
			for (int c = 0; c < fila.length(); c++) {
				if (fila.charAt(c) == '#') {
					context.fill(ix + c, iy + r, ix + c + 1, iy + r + 1, tinta);
				}
			}
		}
	}
}
