# Reglas del juego

Fuente: [Estanciero (juego), Wikipedia](https://es.wikipedia.org/wiki/Estanciero_(juego)). La página tiene partes ambiguas y no incluye alquileres, costos de construcción, valores de hipoteca ni el texto de las cartas. Para eso se conservan los datos que ya tenía el proyecto.

El código de estas reglas está escrito, pero falta compilarlo y probarlo.

## Reglas de la página que cumple el código

| Tema | Regla | Origen |
|---|---|---|
| Dinero inicial | $35.000 por jugador | Ya estaba |
| Dobles | Se vuelve a tirar; al tercer doble, preso | Ya estaba |
| Precios | Los de la página. La Bodega pasó de $3.600 a $3.800 | Ajustado |
| Ferrocarriles | $500, $1.000, $2.000 y $4.000 según la cantidad | Ya estaba |
| Compañías | Dados × 100, × 200 o × 300 según la cantidad | Ya estaba |
| Construcción | Provincia completa, hasta 4 chacras y después una estancia | Corregido |
| Construcción pareja | La diferencia entre campos no puede ser mayor a una chacra | Nuevo |
| Venta de mejoras | El banco paga la mitad de su costo | Ajustado |
| Hipoteca | Se descuenta un 10% al tomarla y se paga otro 10% al levantarla; no se cobra alquiler | Ajustado |
| Comisaría | Se sale con $1.000, doble, carta o esperando 3 turnos | Ajustado: era 1 turno |
| Preso | No cobra alquileres; estar de visita no cuenta | Nuevo |
| Cartas | 16 de Suerte y 16 de Destino; vuelven debajo del mazo | Ajustado: eran 18 y 18, con una carta repetida tres veces en cada mazo |
| Ganador | Quien tiene todas las propiedades | Nuevo; se conservan bancarrota y monto máximo |

## Reglas definidas para este proyecto

La página no las aclara:

- La hipoteca vale la mitad de la escritura.
- Con la provincia completa, el alquiler se duplica.
- Por la salida se cobran $5.000.
- Las cartas que mueven al jugador activan el casillero de llegada. La página solo lo indica para la carta que retrocede tres casilleros.
- Quien quiebra devuelve sus propiedades al banco. La página habla de un remate, que no está implementado.
- El banco compra escrituras y servicios por su valor completo. En la página, los campos se venden entre jugadores.
- El descanso dura hasta 2 turnos. La página dice 2 en una sección y 3 en otra.

## Reglas de la página que faltan

- Remate al mejor postor.
- Compra y venta de propiedades entre jugadores.
- Vender chacras o estancias sin vender el campo.
- Comprar una estancia directamente, sin las 4 chacras.
- Hipotecar ferrocarriles y compañías.
- Entregar propiedades al acreedor para pagar una deuda.
