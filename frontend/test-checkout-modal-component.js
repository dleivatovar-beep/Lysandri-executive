import assert from 'node:assert/strict';
import fs from 'node:fs';
import path from 'node:path';
import { pathToFileURL } from 'node:url';
import { JSDOM } from 'jsdom';
import esbuild from 'esbuild';
import axios from 'axios';
import React from 'react';

const dom = new JSDOM('<!doctype html><html><body></body></html>', {
  url: 'http://localhost/',
});
globalThis.window = dom.window;
globalThis.document = dom.window.document;
Object.defineProperty(globalThis, 'localStorage', {
  configurable: true,
  value: dom.window.localStorage,
});

Object.defineProperty(globalThis, 'sessionStorage', {
  configurable: true,
  value: dom.window.sessionStorage,
});
globalThis.HTMLElement = dom.window.HTMLElement;
globalThis.Node = dom.window.Node;
globalThis.MutationObserver = dom.window.MutationObserver;
globalThis.getComputedStyle = dom.window.getComputedStyle;
Object.defineProperty(globalThis, 'navigator', {
  configurable: true,
  value: dom.window.navigator,
});
Object.defineProperty(globalThis, 'IS_REACT_ACT_ENVIRONMENT', {
  configurable: true,
  value: true,
  writable: true,
});

const { cleanup, fireEvent, render, screen, waitFor } = await import('@testing-library/react');
const originalPost = axios.post;
const originalGet = axios.get;
let postHandler;
let getHandler;
axios.post = (...args) => postHandler(...args);
axios.get = (...args) => getHandler(...args);

let currentAuthUser = null;
globalThis.__mockAuthModule = {
  useAuth: () => ({
    user: currentAuthUser,
    token: currentAuthUser ? 'test-token' : null,
    isAuthenticated: Boolean(currentAuthUser),
    isLoading: false,
    logout: () => { currentAuthUser = null; },
    setSessionUser: (user) => { currentAuthUser = user; },
  }),
};

const componentPath = path.resolve(import.meta.dirname, 'src/components/marketplace/CheckoutModal.tsx');
const compiledPath = path.resolve(import.meta.dirname, '.test-compiled-CheckoutModal.mjs');
const compiled = esbuild.buildSync({
  entryPoints: [componentPath],
  bundle: true,
  format: 'esm',
  platform: 'node',
  write: false,
  external: ['react', 'react-dom', 'axios', 'lucide-react', 'react-router-dom', '../../context/AuthContext'],
  loader: { '.svg': 'text', '.png': 'dataurl', '.css': 'empty' },
});
const source = compiled.outputFiles[0].text.replace(
  /import\s*\{[^}]*useAuth[^}]*\}\s*from\s*['"][^'"]*AuthContext['"];?/g,
  'const { useAuth } = globalThis.__mockAuthModule;',
);
fs.writeFileSync(compiledPath, source, 'utf8');
const { CheckoutModal } = await import(pathToFileURL(compiledPath).href);
const { storeService } = await import(pathToFileURL(path.resolve(import.meta.dirname, 'src/services/storeService.ts')).href);

const playbook = {
  id: 1,
  programId: 101,
  title: 'FinOps y Transformación Digital Cloud',
  tier: 'ENTERPRISE',
  price: 799,
  currency: 'USD',
  activo: true,
  disponibilidadVerificada: true,
  disponibleParaCompra: true,
  precioAprobado: true,
  moodleVerificado: true,
};
const account = {
  id: 'bcp-oficial',
  banco: 'BCP',
  titular: 'LYSANDRI S.A.C.',
  moneda: 'USD',
  tipoCuenta: 'CORRIENTE',
  numeroCuenta: '193-98218491-0-28',
  cci: '002-193-009821849102-18',
  activo: true,
  estado: 'OFICIAL_ACTIVA',
  instrucciones: 'Cuenta para transferencia',
};
const createUrl = '/api/v1/orders/create-checkout-session';
const guestUrl = '/api/v1/orders/guest-session';
let assertions = 0;

function resetStorage() {
  window.sessionStorage.clear();
  currentAuthUser = null;
  window.open = () => {};
}

function renderModal(items) {
  return render(React.createElement(CheckoutModal, {
    isOpen: true,
    onClose: () => {},
    ...(items ? { items } : { playbook }),
  }));
}

async function selectTransferAndFill(email = 'carlos@empresa.pe') {
  fireEvent.click(screen.getByText('Transferencia Bancaria', { exact: true }));
  fireEvent.change(screen.getByPlaceholderText('Ej. Carlos Alberto Mendoza Alarcón'), {
    target: { value: 'Carlos Mendoza' },
  });
  fireEvent.change(screen.getByPlaceholderText('c.mendoza@empresa.com'), {
    target: { value: email },
  });
  fireEvent.change(screen.getByPlaceholderText('Ej. 45892147'), {
    target: { value: '70809010' },
  });
  await waitFor(() => assert.ok(screen.getByText('193-98218491-0-28')));
}

function createRequestCall(calls, handler) {
  return async (url, data, config) => {
    if (url.includes(guestUrl)) {
      calls.guest.push({ url, data, config });
      return { data: { guestSessionToken: 'guest-token-test-101' } };
    }
    if (url.includes(createUrl)) {
      calls.create.push({ url, data, config });
      return handler(url, data, config);
    }
    throw new Error(`POST inesperado: ${url}`);
  };
}

function successfulAccountRequest(izipayDisponible = false) {
  getHandler = async (url) => {
    if (url.includes('metodos-pago')) return { data: { izipayDisponible } };
    if (url.includes('cuentas-bancarias')) return { data: [account] };
    throw new Error(`GET inesperado: ${url}`);
  };
}

try {
  console.log('PRUEBAS DE INTERACCIÓN REAL: CheckoutModal con React Testing Library + jsdom');
  // Una verificación local antigua no se presenta como compra comercial al cambiar de modo.
  resetStorage();
  successfulAccountRequest();
  storeService.saveCheckoutIntent({
    claveIdempotencia:'antigua-local',programId:playbook.programId,buyerScope:'guest_ana@empresa.pe',
    email:'ana@empresa.pe',nombreCompleto:'Ana Temporal',metodoPago:'Transferencia Bancaria',
    codigoOrden:'LOCAL-antigua-verificacion',status:'REGISTRADA',createdAt:Date.now()
  },playbook.programId);
  renderModal();
  fireEvent.change(screen.getByPlaceholderText('c.mendoza@empresa.com'),{target:{value:'ana@empresa.pe'}});
  await waitFor(()=>assert.equal(storeService.getCheckoutIntent('guest_ana@empresa.pe',playbook.programId),null));
  assert.equal(screen.queryByText('LOCAL-antigua-verificacion'),null);
  assert.equal(screen.queryByText('Verificación de transferencia guardada'),null);
  cleanup();
  console.log('PASS UI: la compra comercial no recupera una verificación LOCAL antigua.');


  // a. Compra invitada: el estado de intención se guarda antes de emitir la creación.
  resetStorage();
  let calls = { guest: [], create: [] };
  successfulAccountRequest();
  postHandler = createRequestCall(calls, async (_url, data, config) => {
    const saved = [...Array(window.sessionStorage.length)]
      .map((_, index) => window.sessionStorage.key(index))
      .filter((key) => key?.startsWith('lysandri_checkout_intent_guest_carlos@empresa.pe_'))
      .map((key) => JSON.parse(window.sessionStorage.getItem(key)));
    assert.equal(saved.length, 1, 'La intención debe estar guardada antes de la llamada HTTP');
    assert.equal(saved[0].guestSessionToken, 'guest-token-test-101');
    assert.equal(saved[0].claveIdempotencia, config.headers['X-Idempotency-Key']);
    assert.equal(data.guestSessionToken, 'guest-token-test-101');
    return { data: { codigoOrden: 'ORD-UI-001', guestSessionToken: 'guest-token-test-101' } };
  });
  renderModal();
  await selectTransferAndFill();
  fireEvent.click(screen.getByRole('button', { name: /Registrar Orden y Coordinar Transferencia/i }));
  await waitFor(() => assert.ok(screen.getByText('ORD-UI-001')));
  assert.equal(calls.guest.length, 1);
  assert.equal(calls.create.length, 1);
  assert.ok(calls.create[0].config.headers['X-Idempotency-Key']);
  assert.equal(calls.create[0].config.headers['X-Guest-Session-Token'], 'guest-token-test-101');
  cleanup();
  assertions++;
  console.log('PASS UI a: credencial y clave persistidas antes del POST de creación.');

  // b. Fallo obteniendo guest-session: no crea orden y se recupera el botón.
  resetStorage();
  calls = { guest: [], create: [] };
  successfulAccountRequest();
  postHandler = async (url) => {
    if (url.includes(guestUrl)) {
      calls.guest.push(url);
      throw new Error('No hay conexión con el servidor');
    }
    if (url.includes(createUrl)) calls.create.push(url);
    throw new Error(`POST inesperado: ${url}`);
  };
  renderModal();
  await selectTransferAndFill('fallo@test.pe');
  const submitButton = screen.getByRole('button', { name: /Registrar Orden y Coordinar Transferencia/i });
  fireEvent.click(submitButton);
  await screen.findByText(/No hay conexión con el servidor/);
  await waitFor(() => assert.equal(submitButton.disabled, false));
  assert.equal(calls.guest.length, 1);
  assert.equal(calls.create.length, 0);
  cleanup();
  assertions++;
  console.log('PASS UI b: error de guest-session, botón recuperado y cero POST de creación.');

  // c. Timeout tras registrar: reintento desde UI con mismo idempotency key y credencial.
  resetStorage();
  calls = { guest: [], create: [] };
  successfulAccountRequest();
  const registeredByKey = new Map();
  postHandler = createRequestCall(calls, async (_url, data, config) => {
    const key = config.headers['X-Idempotency-Key'];
    const token = config.headers['X-Guest-Session-Token'];
    if (!registeredByKey.has(key)) registeredByKey.set(key, `ORD-RETRY-${registeredByKey.size + 1}`);
    if (calls.create.length === 1) {
      const error = new Error('timeout after server registered the order');
      error.code = 'ECONNABORTED';
      throw error;
    }
    assert.equal(data.guestSessionToken, token);
    return { data: { codigoOrden: registeredByKey.get(key), guestSessionToken: token } };
  });
  renderModal();
  await selectTransferAndFill('reintento@empresa.pe');
  const retryButton = screen.getByRole('button', { name: /Registrar Orden y Coordinar Transferencia/i });
  fireEvent.click(retryButton);
  await screen.findByText(/Tiempo de espera agotado/);
  await waitFor(() => assert.equal(retryButton.disabled, false));
  fireEvent.click(retryButton);
  await waitFor(() => assert.ok(screen.getByText('ORD-RETRY-1')));
  assert.equal(calls.guest.length, 1, 'El segundo intento debe reutilizar la credencial conservada');
  assert.equal(calls.create.length, 2);
  assert.equal(calls.create[0].config.headers['X-Idempotency-Key'], calls.create[1].config.headers['X-Idempotency-Key']);
  assert.equal(calls.create[0].config.headers['X-Guest-Session-Token'], calls.create[1].config.headers['X-Guest-Session-Token']);
  assert.equal(registeredByKey.size, 1, 'El backend idempotente simulado registra una única orden');
  cleanup();
  assertions++;
  console.log('PASS UI c: retry tras timeout mantiene clave/token y no duplica el registro simulado.');

  // d. Desmontar/montar con el mismo sessionStorage recupera la orden sin otro POST.
  resetStorage();
  calls = { guest: [], create: [] };
  successfulAccountRequest();
  postHandler = createRequestCall(calls, async () => ({
    data: { codigoOrden: 'ORD-RELOAD-1', guestSessionToken: 'guest-token-test-101' },
  }));
  const firstMount = renderModal();
  await selectTransferAndFill('recarga@empresa.pe');
  fireEvent.click(screen.getByRole('button', { name: /Registrar Orden y Coordinar Transferencia/i }));
  await screen.findByText('ORD-RELOAD-1');
  const createdBeforeReload = calls.create.length;
    firstMount.unmount();
  renderModal();

  // No mostrar la orden mientras el correo esté vacío.
  assert.equal(screen.queryByText('ORD-RELOAD-1'), null);

  // El comprador vuelve a introducir su correo.
  fireEvent.change(
    screen.getByPlaceholderText('c.mendoza@empresa.com'),
    { target: { value: 'recarga@empresa.pe' } }
  );

  // Recuperar la orden guardada sin pulsar otra vez Registrar.
  await screen.findByText('ORD-RELOAD-1');
  assert.equal(calls.create.length, createdBeforeReload);
  cleanup();
  assertions++;
  console.log('PASS UI d: remount recupera la orden persistida sin crear otra.');

  // e. Conflicto 409 se muestra, no anuncia éxito y libera el botón.
  resetStorage();
  calls = { guest: [], create: [] };
  successfulAccountRequest();
  postHandler = createRequestCall(calls, async () => {
    const error = new Error('HTTP 409');
    error.response = { status: 409, data: { message: 'Conflicto de idempotencia para esta compra' } };
    throw error;
  });
  renderModal();
  await selectTransferAndFill('conflicto@test.pe');
  const conflictButton = screen.getByRole('button', { name: /Registrar Orden y Coordinar Transferencia/i });
  fireEvent.click(conflictButton);
  await screen.findByText('Conflicto de idempotencia para esta compra');
  await waitFor(() => assert.equal(conflictButton.disabled, false));
  assert.equal(calls.create.length, 1);
  assert.equal(screen.queryByText(/¡Orden Registrada en el Sistema Lysandri!/), null);
  assert.equal(screen.queryByRole('button', { name: /Enviar Comprobante por WhatsApp/i }), null);
  cleanup();
  assertions++;
  console.log('PASS UI e: 409 visible, sin éxito ni WhatsApp, y botón reactivado.');

  // f. Al cambiar la identidad del comprador, no conserva el voucher anterior.
  resetStorage();
  window.sessionStorage.setItem('lysandri_checkout_intent_guest_primero@test.pe_101', JSON.stringify({
    claveIdempotencia: 'old-key',
    programId: 101,
    buyerScope: 'guest_primero@test.pe',
    email: 'primero@test.pe',
    nombreCompleto: 'Comprador Primero',
    tipoComprobante: 'BOLETA',
    numeroDocumento: '11111111',
    metodoPago: 'Transferencia Bancaria',
    codigoOrden: 'ORD-ANTERIOR',
    guestSessionToken: 'old-token',
    status: 'REGISTRADA',
    createdAt: Date.now(),
  }));
  calls = { guest: [], create: [] };
  successfulAccountRequest();
  postHandler = async (url) => { throw new Error(`POST inesperado: ${url}`); };
    const buyerMount = renderModal();

  // Sin identificar al comprador, su orden no debe aparecer.
  assert.equal(screen.queryByText('ORD-ANTERIOR'), null);

  // Introducir el correo del primer comprador.
  fireEvent.change(
    screen.getByPlaceholderText('c.mendoza@empresa.com'),
    { target: { value: 'primero@test.pe' } }
  );

  await screen.findByText('ORD-ANTERIOR');
  currentAuthUser = { id: 202, email: 'segundo@test.pe', nombre: 'Comprador Segundo' };
  buyerMount.rerender(React.createElement(CheckoutModal, { isOpen: true, onClose: () => {}, playbook }));
  await waitFor(() => assert.equal(screen.queryByText('ORD-ANTERIOR'), null));
  assert.equal(calls.create.length, 0);
  cleanup();
  assertions++;
  console.log('PASS UI f: cambio de comprador no muestra ni recupera la orden previa.');

  // g. Solo la acción explícita de nueva orden cambia la clave.
  resetStorage();
  calls = { guest: [], create: [] };
  successfulAccountRequest();
  postHandler = createRequestCall(calls, async () => ({
    data: { codigoOrden: 'ORD-OLD-INTENT', guestSessionToken: 'guest-token-test-101' },
  }));
  renderModal();
  await selectTransferAndFill('nueva@test.pe');
  fireEvent.click(screen.getByRole('button', { name: /Registrar Orden y Coordinar Transferencia/i }));
  await screen.findByText('ORD-OLD-INTENT');
  const previousKey = calls.create[0].config.headers['X-Idempotency-Key'];
  fireEvent.click(screen.getByRole('button', { name: 'Iniciar Nueva Orden' }));
  fireEvent.click(screen.getByRole('button', { name: /Registrar Orden y Coordinar Transferencia/i }));
  await waitFor(() => assert.equal(calls.create.length, 2));
  assert.notEqual(calls.create[1].config.headers['X-Idempotency-Key'], previousKey);
  cleanup();
  assertions++;
  console.log('PASS UI g: nueva compra explícita genera otra clave.');

  // h. El destino backend aparece en pantalla y los errores de carga se muestran.
  resetStorage();
  calls = { guest: [], create: [] };
  successfulAccountRequest();
  postHandler = async (url) => { throw new Error(`POST inesperado: ${url}`); };
  renderModal();
  fireEvent.click(screen.getByText('Transferencia Bancaria', { exact: true }));
  await screen.findByText('193-98218491-0-28');
  assert.ok(screen.getByText('BCP'));
  cleanup();
  resetStorage();
  getHandler = async () => {
    const error = new Error('Backend cuentas no disponible');
    error.response = { data: { message: 'No se pudieron cargar destinos por mantenimiento' } };
    throw error;
  };
  renderModal();
  fireEvent.click(screen.getByText('Transferencia Bancaria', { exact: true }));
  await screen.findByText('No se pudieron cargar destinos por mantenimiento');
  cleanup();
  assertions++;
  console.log('PASS UI h: destino visible y error de carga backend mostrado.');

  // i. Error de red no muestra éxito, no abre WhatsApp y restaura el botón.
  resetStorage();
  calls = { guest: [], create: [] };
  successfulAccountRequest();
  window.openCalls = [];
  window.open = (...args) => window.openCalls.push(args);
  postHandler = createRequestCall(calls, async () => {
    throw new Error('No se pudo conectar con el servidor para registrar la orden.');
  });
  renderModal();
  await selectTransferAndFill('red@test.pe');
  const networkButton = screen.getByRole('button', { name: /Registrar Orden y Coordinar Transferencia/i });
  fireEvent.click(networkButton);
  await screen.findByText(/No se pudo conectar con el servidor/);
  await waitFor(() => assert.equal(networkButton.disabled, false));
  assert.equal(calls.create.length, 1);
  assert.equal(window.openCalls.length, 0);
  assert.equal(screen.queryByText(/¡Orden Registrada en el Sistema Lysandri!/), null);
  cleanup();
  assertions++;
  console.log('PASS UI i: error de red no genera éxito ni abre WhatsApp.');

  // j. Programa no válido: muestra aviso y no envía orden real al backend
  resetStorage();
  calls = { guest: [], create: [] };
  successfulAccountRequest();
  postHandler = createRequestCall(calls, async () => {
    throw new Error('No debe llamar al backend con programa no válido');
  });
  render(React.createElement(CheckoutModal, {
    isOpen: true,
    onClose: () => {},
    playbook: { ...playbook, programId: -1 },
  }));
  await screen.findByText(/La inscripción de este programa todavía no puede confirmarse/);
  assert.equal(screen.queryByText('Transferencia Bancaria', { exact: true }), null);
  assert.equal(calls.create.length, 0, 'Cero peticiones de creación para programa no válido');
  cleanup();
  assertions++;
  console.log('PASS UI j: programa no válido bloquea compra real, muestra aviso claro y no contacta backend.');

  // k. Izipay formToken: muestra formulario incrustado sin redirección externa
  resetStorage();
  calls = { guest: [], create: [] };
  successfulAccountRequest(true);
  window.KR = {
    setFormToken: () => Promise.resolve(),
    renderElements: () => Promise.resolve({ result: 'rendered' }),
    removeForms: () => Promise.resolve(),
    onError: () => {},
    onSubmit: () => {},
  };
  postHandler = createRequestCall(calls, async () => ({
    data: {
      codigoOrden: 'ORD-IZI-TEST',
      formToken: 'mock-form-token-12345',
      publicKey: 'mock-public-key',
    },
  }));
  renderModal();
  var tarjeta = await screen.findByRole('button', { name: /Tarjeta Online/ });
  await waitFor(() => assert.equal(tarjeta.disabled, false));
  fireEvent.click(tarjeta);
  fireEvent.change(screen.getByPlaceholderText('Ej. Carlos Alberto Mendoza Alarcón'), {
    target: { value: 'Carlos Mendoza' },
  });
  fireEvent.change(screen.getByPlaceholderText('c.mendoza@empresa.com'), {
    target: { value: 'izipay@empresa.pe' },
  });
  fireEvent.change(screen.getByPlaceholderText('Ej. 45892147'), {
    target: { value: '70809010' },
  });
  const izipaySubmit = screen.getByRole('button', { name: /Pagar con izipay Online/i });
  fireEvent.click(izipaySubmit);
  await screen.findByText('ORD-IZI-TEST');
  await screen.findByText('Formulario inteligente de pago preparado');
  assert.equal(calls.create.length, 1);
  cleanup();
  delete window.KR;
  assertions++;
  console.log('PASS UI k: izipay formToken renderiza contenedor kr-embedded sin redirección.');

  // l. Validación de respuesta de checkout incompleta (formToken sin publicKey)
  resetStorage();
  calls = { guest: [], create: [] };
  successfulAccountRequest(true);
  postHandler = createRequestCall(calls, async () => ({
    data: {
      codigoOrden: 'ORD-INCOMPLETE',
      formToken: 'mock-form-token-only',
      // publicKey omitido
    },
  }));
  renderModal();
  var tarjeta = await screen.findByRole('button', { name: /Tarjeta Online/ });
  await waitFor(() => assert.equal(tarjeta.disabled, false));
  fireEvent.click(tarjeta);
  fireEvent.change(screen.getByPlaceholderText('Ej. Carlos Alberto Mendoza Alarcón'), {
    target: { value: 'Carlos Mendoza' },
  });
  fireEvent.change(screen.getByPlaceholderText('c.mendoza@empresa.com'), {
    target: { value: 'incomplete@empresa.pe' },
  });
  fireEvent.change(screen.getByPlaceholderText('Ej. 45892147'), {
    target: { value: '70809010' },
  });
  const incompleteBtn = screen.getByRole('button', { name: /Pagar con izipay Online/i });
  fireEvent.click(incompleteBtn);
  await screen.findByText(/Respuesta de checkout incompleta/);
  assert.equal(screen.queryByText('ORD-INCOMPLETE'), null, 'No debe renderizar formulario con respuesta incompleta');
  cleanup();
  assertions++;
  console.log('PASS UI l: respuesta incompleta (falta publicKey) bloquea renderizado y muestra aviso claro.');

  // m. Manejo de error de inicialización y reintento de pasarela
  resetStorage();
  calls = { guest: [], create: [] };
  successfulAccountRequest(true);
  let removeFormsInvoked = false;
  window.KR = {
    setFormToken: () => Promise.reject(new Error('Fallo de inicialización de tarjeta')),
    removeForms: () => { removeFormsInvoked = true; },
  };
  postHandler = createRequestCall(calls, async () => ({
    data: {
      codigoOrden: 'ORD-IZI-ERR',
      formToken: 'mock-token',
      publicKey: 'mock-key',
    },
  }));
  renderModal();
  var tarjeta = await screen.findByRole('button', { name: /Tarjeta Online/ });
  await waitFor(() => assert.equal(tarjeta.disabled, false));
  fireEvent.click(tarjeta);
  fireEvent.change(screen.getByPlaceholderText('Ej. Carlos Alberto Mendoza Alarcón'), {
    target: { value: 'Carlos Mendoza' },
  });
  fireEvent.change(screen.getByPlaceholderText('c.mendoza@empresa.com'), {
    target: { value: 'error@empresa.pe' },
  });
  fireEvent.change(screen.getByPlaceholderText('Ej. 45892147'), {
    target: { value: '70809010' },
  });
  fireEvent.click(screen.getByRole('button', { name: /Pagar con izipay Online/i }));
  await screen.findByText(/No se pudo inicializar el formulario seguro de izipay/);
  assert.ok(screen.getByRole('button', { name: /Reintentar carga de pasarela/i }));

  // n. Volver a opciones de pago limpia formulario y llama a removeForms()
  fireEvent.click(screen.getByRole('button', { name: /Volver a opciones de pago/i }));
  await waitFor(() => assert.equal(screen.queryByText('ORD-IZI-ERR'), null));
  assert.ok(removeFormsInvoked, 'window.KR.removeForms() debe ser invocado al limpiar o cambiar de orden');
  cleanup();
  delete window.KR;
  assertions += 2;
  console.log('PASS UI m & n: errores del SDK muestran reintento y reinicio de orden invoca KR.removeForms().');

  // o. El carrito completo llega al resumen, al payload y a la clave canónica.
  resetStorage();
  calls = { guest: [], create: [] };
  successfulAccountRequest();
  const secondPlaybook = {
    ...playbook,
    id: '202',
    programId: 202,
    title: 'Liderazgo Estratégico',
    price: 299,
  };
  const selectedItems = [playbook, secondPlaybook];
  postHandler = createRequestCall(calls, async (_url, data) => ({
    data: { codigoOrden: 'ORD-MULTI-001', guestSessionToken: 'guest-token-test-101' },
  }));
  const multiModal = renderModal(selectedItems);
  await selectTransferAndFill('multi@empresa.pe');
  assert.ok(screen.getByText('FinOps y Transformación Digital Cloud'));
  assert.ok(screen.getByText('Liderazgo Estratégico'));
  assert.ok(screen.getByText(/Programas incluidos \(2\)/));
  fireEvent.click(screen.getByRole('button', { name: /Registrar Orden y Coordinar Transferencia/i }));
  await screen.findByText('ORD-MULTI-001');
  assert.deepEqual(calls.create[0].data.programaIds, [101, 202]);
  assert.equal(new Set(calls.create[0].data.programaIds).size, 2);
  assert.ok(calls.create[0].data.programaTitulo.includes(playbook.title));
  assert.ok(calls.create[0].data.programaTitulo.includes(secondPlaybook.title));
  const multiKey = calls.create[0].config.headers['X-Idempotency-Key'];
  assert.equal(storeService.resolveTargetKey([202, 101]), '101-202');
  assert.equal(storeService.resolveTargetKey([101, 202]), '101-202');
  assert.notEqual(storeService.resolveTargetKey([101, 203]), '101-202');
  multiModal.rerender(React.createElement(CheckoutModal, {
    isOpen: true,
    onClose: () => {},
    items: [secondPlaybook, playbook],
  }));
  assert.equal(storeService.getCheckoutIntent('guest_multi@empresa.pe', [202, 101])?.claveIdempotencia, multiKey);
  assert.equal(storeService.getCheckoutIntent('guest_multi@empresa.pe', [101, 203]), null);
  cleanup();
  assertions++;
  console.log('PASS UI o: todos los programas/precios se muestran y la petición y clave corresponden al conjunto completo.');

  console.log(`RESULTADO UI: ${assertions}/15 escenarios aprobados (interacciones DOM reales).`);
} finally {
  cleanup();
  axios.post = originalPost;
  axios.get = originalGet;
  dom.window.close();
  if (fs.existsSync(compiledPath)) fs.unlinkSync(compiledPath);
}
