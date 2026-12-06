package com.insti.pasarrapido;

import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/**
 * Boton con texturas propias en el mismo estilo que los del mod de ordenar
 * de David (mismo marco, relieve y paleta, 20x18). La version _sel es roja
 * y sale en modo armado. El tamano se ajusta al del boton vecino.
 */
public class BotonModo extends ButtonWidget {
	private static final Identifier TEX_BAJAR = Identifier.of("pasar-rapido", "textures/gui/boton_bajar.png");
	private static final Identifier TEX_SUBIR = Identifier.of("pasar-rapido", "textures/gui/boton_subir.png");
	private static final Identifier TEX_BAJAR_SEL = Identifier.of("pasar-rapido", "textures/gui/boton_bajar_sel.png");
	private static final Identifier TEX_SUBIR_SEL = Identifier.of("pasar-rapido", "textures/gui/boton_subir_sel.png");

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
		Identifier tex = this.haciaAbajo
				? (activo ? TEX_BAJAR_SEL : TEX_BAJAR)
				: (activo ? TEX_SUBIR_SEL : TEX_SUBIR);
		// Region completa de la textura (20x18) dibujada al tamano del widget,
		// aunque el widget sea mas pequeno que la textura.
		context.drawTexture(tex, getX(), getY(), this.width, this.height, 0.0f, 0.0f, 20, 18, 20, 18);
	}
}
