const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const page = require('../pageobjects/BasePage');

const CREDENTIALS_FILE = path.resolve(__dirname, '../.test-credentials.json');

describe('bitePOS - Flujos Reales de Registro y Autenticación', () => {
    const timestamp = Date.now();
    const credenciales = {
        nombreNegocio: `BurgerLab ${timestamp}`,
        adminEmail: `admin.${timestamp}@bitepos.com`,
        adminPassword: 'Password123',
        cocinaPin: '4321'
    };

    before(async () => {
        fs.writeFileSync(CREDENTIALS_FILE, JSON.stringify(credenciales, null, 2), 'utf-8');
    });

    beforeEach(async () => {
        await page.limpiarEstadoApp();
    });

    it('E2E-AUTH-01: debe registrar un negocio nuevo y cargar el menú semilla en Caja (CP-AUTH-03, CP-CAT-05)', async () => {
        const tabRegistro = await page.byText('Registrar Negocio');
        await tabRegistro.waitForDisplayed({ timeout: 15000 });
        await tabRegistro.click();

        const inputNegocio = await page.editTextByLabel('Nombre del Negocio (ej. Smash Burgers)');
        const inputCorreo = await page.editTextByLabel('Correo del Administrador');
        const inputPass = await page.editTextByLabel('Contraseña de Admin (mínimo 6 car.)');
        const inputPin = await page.editTextByLabel('PIN para Pantalla de Cocina (4 dígitos)');
        const btnRegistrar = await page.byText('Registrar Negocio y Crear Cuenta');

        await page.escribirEnCampo(inputNegocio, credenciales.nombreNegocio);
        await page.escribirEnCampo(inputCorreo, credenciales.adminEmail);
        await page.escribirEnCampo(inputPass, credenciales.adminPassword);
        await page.escribirEnCampo(inputPin, credenciales.cocinaPin);
        await btnRegistrar.click();

        // Esperar redirección a PosScreen tras crear cuenta y poblar menú semilla en Firestore
        const chipTodos = await page.byText('Todos');
        await chipTodos.waitForDisplayed({ timeout: 25000 });
        assert.equal(await chipTodos.isDisplayed(), true);

        // Verificar categoría del menú semilla y folio consecutivo inicial #001
        const catHamburguesas = await page.byText('Hamburguesas');
        const ordenActual = await page.byPartialText('#001');
        assert.equal(await catHamburguesas.isDisplayed(), true);
        assert.equal(await ordenActual.isDisplayed(), true);
    });

    it('E2E-AUTH-02: debe rechazar el inicio de sesión de Admin con contraseña incorrecta (CP-AUTH-04)', async () => {
        const btnAdmin = await page.byText('Caja (Admin)');
        await btnAdmin.waitForDisplayed({ timeout: 15000 });
        await btnAdmin.click();

        const inputEmail = await page.editTextByLabel('Correo de Administrador');
        const inputPassword = await page.editTextByLabel('Contraseña');
        const btnLogin = await page.byText('Ingresar como Administrador');

        await page.escribirEnCampo(inputEmail, credenciales.adminEmail);
        await page.escribirEnCampo(inputPassword, 'ClaveIncorrecta999');
        await btnLogin.click();

        // Esperar a que Firebase rechace las credenciales y el botón vuelva a mostrarse habilitado
        await browser.waitUntil(async () => {
            return await btnLogin.isDisplayed() && await btnLogin.isEnabled();
        }, { timeout: 15000, timeoutMsg: 'No se completó la validación de credenciales incorrectas' });

        assert.equal(await btnLogin.isDisplayed(), true);
    });

    it('E2E-AUTH-03: debe rechazar el inicio de sesión de Cocinero con PIN incorrecto (CP-AUTH-04)', async () => {
            const btnCocinero = await page.byText('Cocina (KDS)');
            await btnCocinero.waitForDisplayed({ timeout: 15000 });
            await btnCocinero.click();

            const inputNegocio = await page.editTextByLabel('Nombre o ID del Negocio');
            const inputPin = await page.editTextByLabel('PIN de Cocina (ej. 1234)');
            const btnLoginCocina = await page.byText('Entrar a Pantalla de Cocina');

            await page.escribirEnCampo(inputNegocio, credenciales.nombreNegocio);
            await page.escribirEnCampo(inputPin, '9999');
            await btnLoginCocina.click();

            const errorMsg = await page.byText('PIN o identificador de negocio no válido.');
            await errorMsg.waitForDisplayed({ timeout: 15000 });
            assert.equal(await errorMsg.isDisplayed(), true);
        });

    it('E2E-AUTH-04: debe iniciar sesión exitosamente como Administrador y abrir Caja (CP-AUTH-01)', async () => {
        const btnAdmin = await page.byText('Caja (Admin)');
        await btnAdmin.waitForDisplayed({ timeout: 15000 });
        await btnAdmin.click();

        const inputEmail = await page.editTextByLabel('Correo de Administrador');
        const inputPassword = await page.editTextByLabel('Contraseña');
        const btnLogin = await page.byText('Ingresar como Administrador');

        await page.escribirEnCampo(inputEmail, credenciales.adminEmail);
        await page.escribirEnCampo(inputPassword, credenciales.adminPassword);
        await btnLogin.click();

        const badgeAdmin = await page.byText('ADMIN');
        const btnComerAqui = await page.byText('Para comer aquí');
        const btnParaLlevar = await page.byText('Para llevar');

        await badgeAdmin.waitForDisplayed({ timeout: 25000 });
        assert.equal(await btnComerAqui.isDisplayed(), true);
        assert.equal(await btnParaLlevar.isDisplayed(), true);
    });

    it('E2E-AUTH-05: debe iniciar sesión exitosamente como Cocinero en Pantalla KDS (CP-AUTH-02)', async () => {
        const btnCocinero = await page.byText('Cocina (KDS)');
        await btnCocinero.waitForDisplayed({ timeout: 15000 });
        await btnCocinero.click();

        const inputNegocio = await page.editTextByLabel('Nombre o ID del Negocio');
        const inputPin = await page.editTextByLabel('PIN de Cocina (ej. 1234)');
        const btnLoginCocina = await page.byText('Entrar a Pantalla de Cocina');

        await page.escribirEnCampo(inputNegocio, credenciales.nombreNegocio);
        await page.escribirEnCampo(inputPin, credenciales.cocinaPin);
        await btnLoginCocina.click();

        // KdsScreen muestra "PANTALLA DE COCINA (KDS)" en tablet o "COCINA (KDS)" en celular
        const tituloKds = await page.byPartialText('COCINA (KDS)');
        await tituloKds.waitForDisplayed({ timeout: 25000 });
        assert.equal(await tituloKds.isDisplayed(), true);

        // Confirmar que no existen controles de cobro ni de administración
        const btnCobrar = await page.byPartialText('Cobrar Comanda');
        assert.equal(await btnCobrar.isDisplayed().catch(() => false), false);
    });
});