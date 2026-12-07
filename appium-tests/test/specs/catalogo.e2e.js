const assert = require('node:assert/strict');
const page = require('../pageobjects/BasePage');

describe('bitePOS - Gestión del Catálogo y Menú', () => {
    const nombreProductoPrueba = `Burger E2E ${Date.now().toString().slice(-4)}`;

    before(async () => {
        const creds = page.obtenerCredencialesPrueba();
        await page.limpiarEstadoApp();
        await page.iniciarSesionAdmin(creds.adminEmail, creds.adminPassword);

        const tabMenu = await page.byText('Menú');
        await tabMenu.waitForDisplayed({ timeout: 10000 });
        await tabMenu.click();

        const tituloMenu = await page.byText('Gestión del Menú y Modificadores');
        await tituloMenu.waitForDisplayed({ timeout: 10000 });
    });

    it('E2E-CAT-01: debe impedir guardar un producto sin nombre o precio y permitir crear uno válido (CP-CAT-01)', async () => {
        const btnNuevo = await page.byText('Nuevo Producto');
        await btnNuevo.click();

        const btnGuardar = await $(
            'android=new UiSelector().clickable(true).childSelector(new UiSelector().text("Guardar Producto"))'
        );
        await btnGuardar.waitForDisplayed({ timeout: 5000 });
        await btnGuardar.click();
        assert.equal(await btnGuardar.isDisplayed(), true);

        await page.escribirEnCampo(await $('(//android.widget.EditText)[1]'), nombreProductoPrueba, false);
        await page.escribirEnCampo(await $('(//android.widget.EditText)[2]'), 'Doble carne con queso cheddar', false);
        await page.escribirEnCampo(await $('(//android.widget.EditText)[3]'), '175', false);

        await browser.pause(300);
        await btnGuardar.click();

        await (await page.byText('Nuevo Producto')).waitForDisplayed({ timeout: 10000 });
        await browser.pause(1000);

        await page.scrollToText(nombreProductoPrueba).catch(() => {});
        const productoCreado = await page.byText(nombreProductoPrueba);
        await productoCreado.waitForDisplayed({ timeout: 5000 });
        assert.equal(await productoCreado.isDisplayed(), true);
    });

    it('E2E-CAT-02: debe desactivar lógicamente un producto y ocultarlo de Caja (CP-CAT-03)', async () => {
            await page.scrollToText(nombreProductoPrueba).catch(() => {});
            let tituloProd = await page.byText(nombreProductoPrueba);
            await tituloProd.waitForDisplayed({ timeout: 5000 });
            let locProd = await tituloProd.getLocation();

            // Si quedó justo encima de la barra inferior, subir suavemente ~250 px sin saltar toda la página
            const { width, height } = await driver.getWindowRect();
            if (locProd.y > height - 260) {
                await driver.execute('mobile: swipeGesture', {
                    left: Math.round(width * 0.2),
                    top: Math.round(height * 0.3),
                    width: Math.round(width * 0.6),
                    height: Math.round(height * 0.5),
                    direction: 'up',
                    percent: 0.35
                });
                await browser.pause(400);
                tituloProd = await page.byText(nombreProductoPrueba);
                locProd = await tituloProd.getLocation();
            }

            const switches = await $$('//*[@checkable="true"]');
            assert.ok(switches.length > 0, 'No se encontraron interruptores de estado en el catálogo');

            // Seleccionar el Switch ubicado dentro de la misma tarjeta que el título
            let switchObjetivo = null;
            let menorDiferencia = Infinity;
            for (const sw of switches) {
                const locSw = await sw.getLocation();
                const dy = locSw.y - locProd.y;
                if (dy >= 0 && dy < 160 && dy < menorDiferencia) {
                    menorDiferencia = dy;
                    switchObjetivo = sw;
                }
            }
            assert.ok(switchObjetivo, `No se encontró el interruptor correspondiente a ${nombreProductoPrueba}`);
            await switchObjetivo.click();

            // Confirmar que el interruptor cambió a estado desactivado
            await browser.waitUntil(
                async () => (await switchObjetivo.getAttribute('checked')) === 'false',
                { timeout: 5000, timeoutMsg: 'El interruptor del producto no cambió a estado Inactivo' }
            );

            const tabPos = await page.byText('Caja / POS');
            await tabPos.click();

            const btnComerAqui = await page.byText('Para comer aquí');
            await btnComerAqui.waitForDisplayed({ timeout: 10000 });

            const productoEnCaja = await page.byText(nombreProductoPrueba);
            assert.equal(await productoEnCaja.isDisplayed().catch(() => false), false);
    });
});