package com.insti.pasarrapido;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PasarRapidoMod implements ClientModInitializer {
	public static final Logger LOGGER = LoggerFactory.getLogger("pasar-rapido");

	@Override
	public void onInitializeClient() {
		LOGGER.info("[Pasar rapido] Mod cargado.");
	}
}
