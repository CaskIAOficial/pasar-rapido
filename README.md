# Pasar rapido

Mod de Minecraft **1.21.1 (Fabric)** para mover de golpe **todos los objetos de un mismo tipo** entre un contenedor (cofre, shulker, barril...) y tu inventario.

## Como se usa

1. Abre un cofre, una shulker, un barril o un cofre de Ender. Veras dos botones nuevos, pequenos y cuadrados: **v** arriba, en la fila del titulo del contenedor, y **^** abajo, en la fila "Inventario". Cada uno copia el tamano del boton del otro mod y se coloca solo a su izquierda, sin taparlo, con el mismo estilo que los del mod de ordenar (texturas propias de 20x18 con el mismo marco, relieve y paleta; flecha dibujada; version roja al armar). (En el inventario normal, mesa de crafteo, hornos, etc. NO aparecen.)
2. Pulsa uno de los botones: se pone **rojo** (modo armado).
3. Haz click en un objeto de esa zona: **todos** los objetos de ese tipo pasan de golpe al otro lado.
   - **v** + click en un objeto del contenedor: todos los de ese tipo bajan a tu inventario.
   - **^** + click en un objeto de tu inventario: todos los de ese tipo suben al contenedor.
4. El modo se desarma solo tras el click. Si pulsas el boton otra vez antes de elegir objeto, se desarma sin mover nada.

## Instalacion

1. Instala [Fabric Loader](https://fabricmc.net/) para Minecraft 1.21.1.
2. Mete el archivo `pasar-rapido-x.y.z.jar` en la carpeta `.minecraft/mods`.
3. No necesita Fabric API.

## Compilar desde el codigo

Necesitas Java 21:

```
./gradlew build
```

El jar queda en `build/libs/`.

## Como funciona por dentro

Un mixin cliente sobre `HandledScreen` anade los dos botones y, cuando el modo esta armado, convierte tu click en `clickSlot` con `QUICK_MOVE` (el equivalente a hacer Shift+click) sobre cada stack del mismo tipo. Son clicks legitimos que el servidor procesa igual que si los hicieras tu a mano: no hay desincronizacion ni trampas.
