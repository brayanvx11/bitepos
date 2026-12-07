const path = require('path');

exports.config = {
    runner: 'local',
    port: 4723,

    specs: [
        './test/specs/**/*.e2e.js'
    ],

    maxInstances: 1,

    capabilities: [{
        maxInstances: 1,
        platformName: 'Android',
        'appium:automationName': 'UiAutomator2',
        'appium:deviceName': process.env.ANDROID_DEVICE || 'Pixel_Tablet',
        'appium:app': path.resolve(__dirname, '../app/build/outputs/apk/debug/app-debug.apk'),
        'appium:appPackage': 'com.example.bitepos',
        'appium:appActivity': 'com.example.bitepos.MainActivity',
        'appium:autoGrantPermissions': true,
        'appium:newCommandTimeout': 120
    }],

    logLevel: 'info',
    bail: 0,
    waitforTimeout: 15000,
    connectionRetryTimeout: 120000,
    connectionRetryCount: 3,

    services: [
        ['appium', {
            command: 'appium',
            args: {
                relaxedSecurity: true
            }
        }]
    ],

    framework: 'mocha',

    reporters: [
        'spec',
        ['allure', {
            outputDir: 'allure-results',
            disableWebdriverStepsReporting: true,
            disableWebdriverScreenshotsReporting: false
        }]
    ],

    mochaOpts: {
        ui: 'bdd',
        timeout: 90000
    },

    /**
     * Toma una captura de pantalla al finalizar cada prueba (aprobada o fallida)
     * para adjuntarla al informe de Allure como evidencia.
     */
    afterTest: async function () {
        await browser.takeScreenshot();
    }
};
