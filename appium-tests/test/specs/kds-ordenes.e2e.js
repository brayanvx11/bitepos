const assert = require('node:assert/strict');
const page = require('../pageobjects/BasePage');

describe('bitePOS - Pantalla de Cocina (KDS), Entrega y Cancelación', () => {
    let creds;

    before(async () => {
        creds = page.obtenerCredencialesPrueba();
    });

    it('E2E-KDS-01: debe reflejar en Cocina (KDS) una orden cobrada en Caja con modalidad y notas (CP-POS-05, CP-KDS-01)', async () => {
        await page.limpiarEstadoApp();
        await page.iniciarSesionAdmin(creds.adminEmail, creds.adminPassword);

        const producto = await page.byText('Hamburguesa Clásica');
        await producto.waitForDisplayed({ timeout: 10000 });
        await producto.click();

        await (await page.byText('Agregar a Comanda')).waitForDisplayed({ timeout: 5000 });

        const inputNotas = await $('android.widget.EditText');
        await page.escribirEnCampo(inputNotas, 'Carne bien cocida', false);

        const btnAgregar = await page.byText('Agregar a Comanda');
        await btnAgregar.click();

        const btnCobrar = await page.byText('Cobrar Comanda');
        await btnCobrar.click();

        const btnTarjeta = await page.byText('Pago con Tarjeta');
        await btnTarjeta.waitForDisplayed({ timeout: 5000 });
        await btnTarjeta.click();

        const btnListo = await page.byText('Listo / Siguiente Orden');
        await btnListo.waitForDisplayed({ timeout: 15000 });
        await btnListo.click();

        const btnLogout = await page.byContentDesc('Cerrar Sesión');
        await btnLogout.click();

        await page.iniciarSesionCocinero(creds.nombreNegocio, creds.cocinaPin);

        const modalidadKds = await page.byText('PARA COMER AQUÍ');
        const notaKds = await page.byPartialText('CARNE BIEN COCIDA');
        await modalidadKds.waitForDisplayed({ timeout: 15000 });
        assert.equal(await modalidadKds.isDisplayed(), true);
        assert.equal(await notaKds.isDisplayed(), true);
    });

    it('E2E-KDS-02: debe permitir al Administrador marcar la orden como entregada (CP-KDS-04)', async () => {
        const btnSalirKds = await page.byContentDesc('Salir');
        if (await btnSalirKds.isDisplayed().catch(() => false)) {
            await btnSalirKds.click();
            await page.iniciarSesionAdmin(creds.adminEmail, creds.adminPassword);
        }

        const tabOrdenes = await page.byText('Órdenes');
        await tabOrdenes.waitForDisplayed({ timeout: 10000 });
        await tabOrdenes.click();

        const btnEntregada = await $(
            'android=new UiSelector().clickable(true).childSelector(new UiSelector().text("Marcar Entregada"))'
        );
        await btnEntregada.waitForDisplayed({ timeout: 15000 });
        await browser.pause(500);
        await btnEntregada.click();

        const msgVacio = await page.byText('No hay órdenes pendientes en este momento.');
        await msgVacio.waitForDisplayed({ timeout: 10000 });
        assert.equal(await msgVacio.isDisplayed(), true);
    });

    it('E2E-ORD-01: debe permitir cancelar una orden activa y retirarla de pendientes (CP-ORD-01)', async () => {
        const tabPos = await page.byText('Caja / POS');
        await tabPos.click();

        const producto = await page.byText('Hamburguesa Clásica');
        await producto.waitForDisplayed({ timeout: 10000 });
        await producto.click();

        const btnAgregar = await page.byText('Agregar a Comanda');
        await btnAgregar.waitForDisplayed({ timeout: 5000 });
        await btnAgregar.click();

        const btnCobrar = await page.byText('Cobrar Comanda');
        await btnCobrar.click();

        const btnTransferencia = await page.byText('Transferencia Electrónica');
        await btnTransferencia.waitForDisplayed({ timeout: 5000 });
        await btnTransferencia.click();

        const btnListo = await page.byText('Listo / Siguiente Orden');
        await btnListo.waitForDisplayed({ timeout: 15000 });
        await btnListo.click();

        const tabOrdenes = await page.byText('Órdenes');
        await tabOrdenes.click();

        const btnCancelar = await $(
            'android=new UiSelector().clickable(true).childSelector(new UiSelector().text("Cancelar"))'
        );
        await btnCancelar.waitForDisplayed({ timeout: 10000 });
        await browser.pause(500);
        await btnCancelar.click();

        const btnConfirmarCancelacion = await $(
            'android=new UiSelector().clickable(true).childSelector(new UiSelector().text("Confirmar Cancelación"))'
        );
        await btnConfirmarCancelacion.waitForDisplayed({ timeout: 5000 });
        await btnConfirmarCancelacion.click();

        const msgVacio = await page.byText('No hay órdenes pendientes en este momento.');
        await msgVacio.waitForDisplayed({ timeout: 10000 });
        assert.equal(await msgVacio.isDisplayed(), true);
    });
});