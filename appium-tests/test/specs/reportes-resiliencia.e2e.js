const assert = require('node:assert/strict');
const page = require('../pageobjects/BasePage');

describe('bitePOS - Reportes Financieros y Resiliencia Offline', () => {

    before(async () => {
            // Garantiza que el emulador tenga red antes de iniciar sesión
            await driver.execute('mobile: shell', { command: 'svc', args: ['wifi', 'enable'] }).catch(() => {});
            const creds = page.obtenerCredencialesPrueba();
            await page.limpiarEstadoApp();
            await page.iniciarSesionAdmin(creds.adminEmail, creds.adminPassword);
        });

    it('E2E-REP-01: debe mostrar métricas financieras, rotación de productos y excluir órdenes canceladas (CP-REP-01, CP-ORD-02)', async () => {
        const tabReportes = await page.byText('Reportes');
        await tabReportes.waitForDisplayed({ timeout: 10000 });
        await tabReportes.click();

        const tituloReportes = await page.byText('Reportes de Ventas y Planeación');
        await tituloReportes.waitForDisplayed({ timeout: 15000 });
        assert.equal(await tituloReportes.isDisplayed(), true);

        const cardVentas = await page.byText('Ventas Totales');
        const cardEfectivo = await page.byText('Efectivo');
        const cardTarjeta = await page.byText('Tarjeta');
        assert.equal(await cardVentas.isDisplayed(), true);
        assert.equal(await cardEfectivo.isDisplayed(), true);
        assert.equal(await cardTarjeta.isDisplayed(), true);

        const secRotacion = await page.scrollToPartialText('Planeación de Insumos');
        assert.equal(await secRotacion.isDisplayed(), true);

        const avisoCanceladas = await page.scrollToPartialText('Excluidas de las sumatorias');
        assert.equal(await avisoCanceladas.isDisplayed(), true);
    });

    it('E2E-REP-02: debe permitir filtrar reportes por periodo y horario (CP-REP-02)', async () => {
        await $(`android=new UiScrollable(new UiSelector().scrollable(true)).scrollToBeginning(3)`);

        const chip7Dias = await page.byText('Últimos 7 Días');
        await chip7Dias.waitForDisplayed({ timeout: 5000 });
        await chip7Dias.click();

        const chipTarde = await page.byText('Tarde (12-17h)');
        await chipTarde.click();

        const chipHoy = await page.byText('Hoy');
        const chipTodoDia = await page.byText('Todo el día');
        await chipHoy.click();
        await chipTodoDia.click();

        const tituloReportes = await page.byText('Reportes de Ventas y Planeación');
        assert.equal(await tituloReportes.isDisplayed(), true);
    });

    it('E2E-OFF-01: debe mostrar el banner de modo sin conexión al perder red y ocultarlo al reconectar (RFN07)', async () => {
            const tabPos = await page.byText('Caja / POS');
            await tabPos.click();

            try {
                await driver.execute('mobile: shell', { command: 'svc', args: ['wifi', 'disable'] });

                const bannerOffline = await page.byText('Sin conexión — sincronización pausada');
                await bannerOffline.waitForDisplayed({ timeout: 15000 });
                assert.equal(await bannerOffline.isDisplayed(), true);
            } finally {
                await driver.execute('mobile: shell', { command: 'svc', args: ['wifi', 'enable'] });
            }

            const bannerOffline = await page.byText('Sin conexión — sincronización pausada');
            await bannerOffline.waitForDisplayed({ timeout: 45000, reverse: true });
            assert.equal(await bannerOffline.isDisplayed().catch(() => false), false);
        });
});