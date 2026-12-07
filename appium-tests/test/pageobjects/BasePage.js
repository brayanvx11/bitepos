const fs = require('node:fs');
const path = require('node:path');

const CREDENTIALS_FILE = path.resolve(__dirname, '../.test-credentials.json');

class BasePage {
    byText(text) {
        return $(`android=new UiSelector().text("${text}")`);
    }

    byPartialText(text) {
        return $(`android=new UiSelector().textContains("${text}")`);
    }

    byContentDesc(desc) {
        return $(`android=new UiSelector().description("${desc}")`);
    }

    byTestTag(tag) {
        return $(`android=new UiSelector().resourceId("${tag}")`);
    }

    editTextByLabel(label) {
        return $(`//android.widget.EditText[.//android.widget.TextView[@text="${label}"]]`);
    }

    scrollToText(text) {
        return $(`android=new UiScrollable(new UiSelector().scrollable(true)).scrollTextIntoView("${text}")`);
    }

    scrollToPartialText(text) {
        return $(`android=new UiScrollable(new UiSelector().scrollable(true)).scrollIntoView(new UiSelector().textContains("${text}"))`);
    }

    async escribirEnCampo(elemento, valor, ocultarTeclado = true) {
            await elemento.waitForDisplayed({ timeout: 10000 });
            await elemento.click();
            await elemento.clearValue();
            if (valor !== '') {
                await elemento.setValue(valor);
            }
            if (ocultarTeclado) {
                await driver.hideKeyboard().catch(() => {});
            }
    }

    async limpiarEstadoApp() {
        await driver.execute('mobile: shell', {
            command: 'settings',
            args: ['put', 'secure', 'show_ime_with_hard_keyboard', '0']
        }).catch(() => {});
        await driver.terminateApp('com.example.bitepos').catch(() => {});
        await driver.execute('mobile: clearApp', { appId: 'com.example.bitepos' });
        await driver.activateApp('com.example.bitepos');
    }

    obtenerCredencialesPrueba() {
        if (!fs.existsSync(CREDENTIALS_FILE)) {
            throw new Error('No se encontró .test-credentials.json. Ejecuta auth-flujos.e2e.js primero.');
        }
        return JSON.parse(fs.readFileSync(CREDENTIALS_FILE, 'utf-8'));
    }

    async iniciarSesionAdmin(email, password) {
        const btnAdmin = await this.byText('Caja (Admin)');
        await btnAdmin.waitForDisplayed({ timeout: 15000 });
        await btnAdmin.click();

        const inputEmail = await this.editTextByLabel('Correo de Administrador');
        const inputPassword = await this.editTextByLabel('Contraseña');

        await this.escribirEnCampo(inputEmail, email, true);
        await this.escribirEnCampo(inputPassword, password, true);

        const btnLogin = await this.byText('Ingresar como Administrador');
        await btnLogin.waitForDisplayed({ timeout: 5000 });
        await btnLogin.click();

        const badgeAdmin = await this.byText('ADMIN');
        await badgeAdmin.waitForDisplayed({ timeout: 25000 });
    }

    async iniciarSesionCocinero(nombreNegocio, pin) {
        const btnCocinero = await this.byText('Cocina (KDS)');
        await btnCocinero.waitForDisplayed({ timeout: 15000 });
        await btnCocinero.click();

        const inputNegocio = await this.editTextByLabel('Nombre o ID del Negocio');
        const inputPin = await this.editTextByLabel('PIN de Cocina (ej. 1234)');

        await this.escribirEnCampo(inputNegocio, nombreNegocio, true);
        await this.escribirEnCampo(inputPin, pin, true);

        const btnLoginCocina = await this.byText('Entrar a Pantalla de Cocina');
        await btnLoginCocina.waitForDisplayed({ timeout: 5000 });
        await btnLoginCocina.click();

        const tituloKds = await this.byPartialText('COCINA (KDS)');
        await tituloKds.waitForDisplayed({ timeout: 25000 });
    }
}

module.exports = new BasePage();