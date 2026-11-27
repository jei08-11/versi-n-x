# JEI ESTIRAR X

Proyecto Android Studio (Kotlin) para probar cambios del tamaño lógico de pantalla usando Shizuku.

## Importante
- Requiere Shizuku iniciado y permiso concedido a JEI ESTIRAR X.
- Requiere permiso Android de mostrar sobre otras aplicaciones para el botón flotante.
- `wm size` cambia el tamaño lógico de TODO el dispositivo, no únicamente Blood Strike. XOS/Android puede ignorar o limitar el comando.
- Usa **RESTAURAR ORIGINAL** para ejecutar `wm size reset`.
- El proyecto fuente no es un APK ya compilado. Se debe abrir en Android Studio y compilar.

## Abrir
1. Descomprime el ZIP.
2. Abre la carpeta `JeiEstirarX` en Android Studio.
3. Espera la sincronización de Gradle.
4. Compila `app > assembleDebug`.
5. Instala el APK de `app/build/outputs/apk/debug/`.

## Shizuku
Instala Shizuku desde su sitio oficial: https://shizuku.rikka.app/
En Android 11 o superior se puede iniciar mediante Depuración inalámbrica. Shizuku debe volver a iniciarse después de reiniciar el teléfono.
