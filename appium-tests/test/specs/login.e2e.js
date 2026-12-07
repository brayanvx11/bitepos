const assert = require('node:assert/strict');
const page = require('../pageobjects/BasePage');

describe('bitePOS - Autenticación (Validaciones y Roles)', () => {

    before(async () => {
        await page.limpiarEstadoApp();
    });

    beforeEach(async () => {
        const tabLogin = await page.byText('Iniciar Sesión');
        if (await tabLogin.isDisplayed().catch(() => false)) {
            await tabLogin.click();
        }
    });

    it('E2E-LOGIN-01: debe mostrar los controles de inicio de sesión y permitir cambiar de rol (RF02)', async () => {
        const btnAdmin = await page.byText('Caja (Admin)');
        const btnCocinero = await page.byText('Cocina (KDS)');
        const inputEmail = await page.editTextByLabel('Correo de Administrador');
        const inputPassword = await page.editTextByLabel('Contraseña');
        const btnLogin = await page.byText('Ingresar como Administrador');

        await btnAdmin.waitForDisplayed({ timeout: 15000 });
        assert.equal(await btnCocinero.isDisplayed(), true);
        assert.equal(await inputEmail.isDisplayed(), true);
        assert.equal(await inputPassword.isDisplayed(), true);
        assert.equal(await btnLogin.isDisplayed(), true);

        // Cambiar a rol Cocinero y regresar a Admin
        await btnCocinero.click();
        const btnLoginCocina = await page.byText('Entrar a Pantalla de Cocina');
        await btnLoginCocina.waitForDisplayed({ timeout: 5000 });

        await btnAdmin.click();
        await btnLogin.waitForDisplayed({ timeout: 5000 });
    });

    it('E2E-LOGIN-02: debe mostrar mensaje de validación si se intenta ingresar sin correo (CP-AUTH-04)', async () => {
        const btnAdmin = await page.byText('Caja (Admin)');
        await btnAdmin.click();

        const inputEmail = await page.editTextByLabel('Correo de Administrador');
        const inputPassword = await page.editTextByLabel('Contraseña');

        await page.escribirEnCampo(inputEmail, '');
        await page.escribirEnCampo(inputPassword, '123456');

        const btnLogin = await page.byText('Ingresar como Administrador');
        await btnLogin.click();

        const errorMsg = await page.byText('Ingresa tu correo y contraseña.');
        await errorMsg.waitForDisplayed({ timeout: 5000 });
        assert.equal(await errorMsg.isDisplayed(), true);
    });

    it('E2E-LOGIN-03: debe mostrar mensaje de validación si se intenta ingresar sin contraseña (CP-AUTH-04)', async () => {
        const btnAdmin = await page.byText('Caja (Admin)');
        await btnAdmin.click();

        const inputEmail = await page.editTextByLabel('Correo de Administrador');
        const inputPassword = await page.editTextByLabel('Contraseña');

        await page.escribirEnCampo(inputEmail, 'admin@bitepos.com');
        await page.escribirEnCampo(inputPassword, '');

        const btnLogin = await page.byText('Ingresar como Administrador');
        await btnLogin.click();

        const errorMsg = await page.byText('Ingresa tu correo y contraseña.');
        await errorMsg.waitForDisplayed({ timeout: 5000 });
        assert.equal(await errorMsg.isDisplayed(), true);
    });

    it('E2E-LOGIN-04: debe validar campos vacíos al intentar ingresar como Cocinero (KDS) (CP-AUTH-04)', async () => {
        const btnCocinero = await page.byText('Cocina (KDS)');
        await btnCocinero.click();

        const inputPin = await page.editTextByLabel('PIN de Cocina (ej. 1234)');
        await page.escribirEnCampo(inputPin, '');

        const btnLoginCocina = await page.byText('Entrar a Pantalla de Cocina');
        await btnLoginCocina.click();

        const errorMsg = await page.byText('Ingresa el código/nombre del negocio y el PIN de cocina.');
        await errorMsg.waitForDisplayed({ timeout: 5000 });
        assert.equal(await errorMsg.isDisplayed(), true);
    });
});