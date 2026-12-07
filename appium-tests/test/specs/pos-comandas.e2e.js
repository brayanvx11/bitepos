const assert = require('node:assert/strict');
const page = require('../pageobjects/BasePage');

describe('bitePOS - Flujo de Caja (POS) y Cobro', () => {

    before(async () => {
        const creds = page.obtenerCredencialesPrueba();
        await page.limpiarEstadoApp();
        await page.iniciarSesionAdmin(creds.adminEmail, creds.adminPassword);
    });

    it('E2E-POS-01: debe filtrar el catálogo al seleccionar categorías del menú (CP-CAT-02)', async () => {
        const chipHamburguesas = await page.byText('Hamburguesas');
        await chipHamburguesas.waitForDisplayed({ timeout: 10000 });
        await chipHamburguesas.click();

        const productoHamburguesa = await page.byText('Hamburguesa Clásica');
        await productoHamburguesa.waitForDisplayed({ timeout: 5000 });
        assert.equal(await productoHamburguesa.isDisplayed(), true);

        const chipTodos = await page.byText('Todos');
        await chipTodos.click();
    });

    it('E2E-POS-02: debe personalizar un producto con modificador y nota de preparación (CP-CAT-04, CP-POS-01, CP-POS-03)', async () => {
        const btnParaLlevar = await page.byText('Para llevar');
        await btnParaLlevar.click();

        const producto = await page.byText('Hamburguesa Clásica');
        await producto.waitForDisplayed({ timeout: 5000 });
        await producto.click();

        await (await page.byText('Agregar a Comanda')).waitForDisplayed({ timeout: 5000 });

        const primerCheckbox = await $('android.widget.CheckBox');
        if (await primerCheckbox.isDisplayed().catch(() => false)) {
            await primerCheckbox.click();
        }

        const inputNotas = await $('android.widget.EditText');
        await page.escribirEnCampo(inputNotas, 'Sin pepinillos', false);

        const btnAgregarComanda = await page.byText('Agregar a Comanda');
        await btnAgregarComanda.waitForDisplayed({ timeout: 5000 });
        await btnAgregarComanda.click();

        const notaEnComanda = await page.byPartialText('Sin pepinillos');
        const btnCobrar = await page.byText('Cobrar Comanda');
        await notaEnComanda.waitForDisplayed({ timeout: 5000 });
        assert.equal(await btnCobrar.isEnabled(), true);
    });

    it('E2E-POS-03: debe completar el cobro en Efectivo y mostrar el ticket digital (CP-POS-02, CP-PAY-01)', async () => {
            const carritoVacio = await page.byText('Agrega productos desde el menú');
            if (await carritoVacio.isDisplayed().catch(() => false)) {
                const producto = await page.byText('Hamburguesa Clásica');
                await producto.click();
                const btnAgregar = await page.byText('Agregar a Comanda');
                await btnAgregar.waitForDisplayed({ timeout: 5000 });
                await btnAgregar.click();
            }

            const btnCobrar = await page.byText('Cobrar Comanda');
            await btnCobrar.waitForDisplayed({ timeout: 5000 });
            await btnCobrar.click();

            const tituloMetodo = await page.byText('Seleccionar Método de Pago');
            await tituloMetodo.waitForDisplayed({ timeout: 5000 });

            const btnEfectivo = await page.byText('Efectivo');
            await btnEfectivo.click();

            const tituloExito = await page.byText('¡Orden Cobrada con Éxito!');
            await tituloExito.waitForDisplayed({ timeout: 15000 });
            assert.equal(await tituloExito.isDisplayed(), true);

            const btnListo = await page.byText('Listo / Siguiente Orden');
            await btnListo.click();
        });
});