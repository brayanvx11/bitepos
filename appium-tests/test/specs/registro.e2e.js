const assert = require('node:assert/strict');
const page = require('../pageobjects/BasePage');

describe('bitePOS - Registro de Negocio (Validaciones)', () => {

    before(async () => {
        await page.limpiarEstadoApp();
    });

    beforeEach(async () => {
        const tabRegistro = await page.byText('Registrar Negocio');
        await tabRegistro.waitForDisplayed({ timeout: 15000 });
        await tabRegistro.click();
    });

    it('E2E-REG-01: debe abrir la pestaña Registrar Negocio y mostrar todos los campos (RF03)', async () => {
        const inputNegocio = await page.editTextByLabel('Nombre del Negocio (ej. Smash Burgers)');
        const inputCorreo = await page.editTextByLabel('Correo del Administrador');
        const inputPass = await page.editTextByLabel('Contraseña de Admin (mínimo 6 car.)');
        const inputPin = await page.editTextByLabel('PIN para Pantalla de Cocina (4 dígitos)');
        const btnRegistrar = await page.byText('Registrar Negocio y Crear Cuenta');

        await inputNegocio.waitForDisplayed({ timeout: 5000 });
        assert.equal(await inputCorreo.isDisplayed(), true);
        assert.equal(await inputPass.isDisplayed(), true);
        assert.equal(await inputPin.isDisplayed(), true);
        assert.equal(await btnRegistrar.isDisplayed(), true);
    });

    it('E2E-REG-02: debe mostrar error si se intenta registrar con campos vacíos (CP-AUTH-04)', async () => {
        const inputNegocio = await page.editTextByLabel('Nombre del Negocio (ej. Smash Burgers)');
        const inputCorreo = await page.editTextByLabel('Correo del Administrador');
        const inputPass = await page.editTextByLabel('Contraseña de Admin (mínimo 6 car.)');
        const inputPin = await page.editTextByLabel('PIN para Pantalla de Cocina (4 dígitos)');

        await page.escribirEnCampo(inputNegocio, '');
        await page.escribirEnCampo(inputCorreo, '');
        await page.escribirEnCampo(inputPass, '');
        await page.escribirEnCampo(inputPin, '');

        const btnRegistrar = await page.byText('Registrar Negocio y Crear Cuenta');
        await btnRegistrar.click();

        const errorMsg = await page.byText('Por favor completa todos los campos requeridos.');
        await errorMsg.waitForDisplayed({ timeout: 5000 });
        assert.equal(await errorMsg.isDisplayed(), true);
    });

    it('E2E-REG-03: debe validar que la contraseña tenga al menos 6 caracteres (CP-AUTH-04)', async () => {
        const inputNegocio = await page.editTextByLabel('Nombre del Negocio (ej. Smash Burgers)');
        const inputCorreo = await page.editTextByLabel('Correo del Administrador');
        const inputPass = await page.editTextByLabel('Contraseña de Admin (mínimo 6 car.)');
        const inputPin = await page.editTextByLabel('PIN para Pantalla de Cocina (4 dígitos)');

        await page.escribirEnCampo(inputNegocio, 'Burgers Prueba');
        await page.escribirEnCampo(inputCorreo, 'prueba@bitepos.com');
        await page.escribirEnCampo(inputPass, '123');
        await page.escribirEnCampo(inputPin, '1234');

        const btnRegistrar = await page.byText('Registrar Negocio y Crear Cuenta');
        await btnRegistrar.click();

        const errorMsg = await page.byText('La contraseña debe tener al menos 6 caracteres.');
        await errorMsg.waitForDisplayed({ timeout: 5000 });
        assert.equal(await errorMsg.isDisplayed(), true);
    });

    it('E2E-REG-04: debe validar que el PIN de cocina tenga al menos 4 dígitos (CP-AUTH-04)', async () => {
        const inputNegocio = await page.editTextByLabel('Nombre del Negocio (ej. Smash Burgers)');
        const inputCorreo = await page.editTextByLabel('Correo del Administrador');
        const inputPass = await page.editTextByLabel('Contraseña de Admin (mínimo 6 car.)');
        const inputPin = await page.editTextByLabel('PIN para Pantalla de Cocina (4 dígitos)');

        await page.escribirEnCampo(inputNegocio, 'Burgers Prueba');
        await page.escribirEnCampo(inputCorreo, 'prueba@bitepos.com');
        await page.escribirEnCampo(inputPass, '123456');
        await page.escribirEnCampo(inputPin, '12');

        const btnRegistrar = await page.byText('Registrar Negocio y Crear Cuenta');
        await btnRegistrar.click();

        const errorMsg = await page.byText('El PIN de cocina debe tener al menos 4 dígitos.');
        await errorMsg.waitForDisplayed({ timeout: 5000 });
        assert.equal(await errorMsg.isDisplayed(), true);
    });
});