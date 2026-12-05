import React, { useState, useEffect } from 'react';
import './checkout-modal.css';
import {
  X,
  AlertCircle,
  LoaderCircle,
<<<<<<< Updated upstream
=======
import React, { useState, useEffect, useCallback, useRef } from 'react';
import './checkout-modal.css';
import { VoucherWhatsApp } from './VoucherWhatsApp';
import {
  X,
  Lock,
  FileText,
  Building,
  AlertCircle,
  LoaderCircle,
  ShieldCheck,
  GraduationCap,
  Sparkles,
>>>>>>> origin/feature/danny-desarrollo
=======
>>>>>>> Stashed changes
  CreditCard,
  Smartphone,
  Building2,
  Copy,
  Check,
  MessageCircle,
  ArrowRight,
<<<<<<< Updated upstream
<<<<<<< HEAD
<<<<<<< HEAD
=======
  ExternalLink,
=======
>>>>>>> origin/feature/danny-desarrollo
  CheckCircle2,
  HeartHandshake,
>>>>>>> origin/feature/danny-desarrollo
=======
>>>>>>> Stashed changes
} from 'lucide-react';
import visaLogo from '../../assets/payment-logos/visa.svg';
import mastercardLogo from '../../assets/payment-logos/mastercard.svg';
import amexLogo from '../../assets/payment-logos/american-express.svg';
import dinersLogo from '../../assets/payment-logos/diners.svg';
import yapeLogo from '../../assets/payment-logos/yape.png';
import bcpLogo from '../../assets/payment-logos/bcp.svg';
import interbankLogo from '../../assets/payment-logos/interbank.svg';
import { Playbook } from '../../types';
import { storeService } from '../../services/storeService';
import { useAuth } from '../../context/AuthContext';
import { compraClientePruebaService } from '../../services/comprasPruebaService';
import { CompraClientePrueba } from './CompraClientePrueba';
import { isPlaybookPurchasable, getUnpurchasableReason } from '../../context/CartContext';
import { enqueueSdkOperation, getGlobalSdkOwnership, loadKryptonClientScript } from './checkoutSdk';

export interface CheckoutModalProps {
  isOpen: boolean;
  onClose: () => void;
  playbook?: Playbook | null;
  items?: Playbook[];
}

export type PaymentMethod = 'IZIPAY' | 'YAPE_PLIN' | 'TRANSFERENCIA';

<<<<<<< Updated upstream
<<<<<<< HEAD
<<<<<<< HEAD
=======
// Gestor centralizado de carga de script de Krypton (compartido entre sesiones)
export type ScriptLoadStatus = 'IDLE' | 'LOADING' | 'LOADED' | 'FAILED';
let kryptonScriptStatus: ScriptLoadStatus = 'IDLE';
let kryptonScriptPromise: Promise<any> | null = null;

// Contador global incremental para sesiones de Izipay (garantiza unicidad entre diferentes montajes)
let globalSessionSequence = 0;

// Estado de propiedad global del SDK entre instancias del componente
export interface GlobalSdkOwnership {
  activeRequestedSessionId: string | null;
  activeOwnerSessionId: string | null;
  ownerInstanceId: string | null;
}

export const getGlobalSdkOwnership = (): GlobalSdkOwnership => {
  if (typeof window !== 'undefined') {
    if (!(window as any).__krSdkOwnership) {
      (window as any).__krSdkOwnership = {
        activeRequestedSessionId: null,
        activeOwnerSessionId: null,
        ownerInstanceId: null,
      };
    }
    return (window as any).__krSdkOwnership;
  }
  return {
    activeRequestedSessionId: null,
    activeOwnerSessionId: null,
    ownerInstanceId: null,
  };
};

export const resetGlobalSdkOwnership = (): void => {
  const state = getGlobalSdkOwnership();
  state.activeRequestedSessionId = null;
  state.activeOwnerSessionId = null;
  state.ownerInstanceId = null;
};

export const getKryptonScriptStatus = (): ScriptLoadStatus => kryptonScriptStatus;

export const resetKryptonScriptLoader = (): void => {
  kryptonScriptStatus = 'IDLE';
  kryptonScriptPromise = null;
  if (typeof document !== 'undefined') {
    const existing = document.getElementById('izipay-krypton-client-sdk');
    if (existing) {
      existing.remove();
    }
  }
};

export const loadKryptonClientScript = (publicKey: string): Promise<any> => {
  if (typeof window === 'undefined') {
    return Promise.resolve(null);
  }

  if ((window as any).KR) {
    kryptonScriptStatus = 'LOADED';
    kryptonScriptPromise = null;
    return Promise.resolve((window as any).KR);
  }

  if (kryptonScriptStatus === 'LOADING' && kryptonScriptPromise) {
    return kryptonScriptPromise;
  }

  const scriptId = 'izipay-krypton-client-sdk';
  if (typeof document !== 'undefined') {
    const existing = document.getElementById(scriptId);
    if (existing) {
      existing.remove();
    }
  }

  kryptonScriptStatus = 'LOADING';
  kryptonScriptPromise = new Promise((resolve, reject) => {
    if (typeof document === 'undefined') {
      kryptonScriptStatus = 'LOADED';
      kryptonScriptPromise = null;
      resolve((window as any).KR || null);
      return;
    }

    const script = document.createElement('script');
    script.id = scriptId;
    script.src = 'https://static.micuentaweb.pe/static/js/krypton-client/V4.0/stable/kr-payment-form.min.js';
    script.setAttribute('kr-public-key', publicKey);
    script.setAttribute('kr-post-url-success', '');
    script.setAttribute('kr-spa-mode', 'true');

    script.onload = () => {
      kryptonScriptStatus = 'LOADED';
      kryptonScriptPromise = null;
      resolve((window as any).KR);
    };

    script.onerror = () => {
      kryptonScriptStatus = 'FAILED';
      kryptonScriptPromise = null;
      if (script.parentNode) {
        script.parentNode.removeChild(script);
      }
      reject(new Error('Error de conexión al cargar la pasarela segura izipay. Por favor verifique su conexión e intente nuevamente.'));
    };

    document.head.appendChild(script);
  });

  return kryptonScriptPromise;
};

// Cola de serialización para operaciones asíncronas globales sobre el SDK (KR)
let activeSdkOperationPromise: Promise<any> = Promise.resolve();

export function enqueueSdkOperation<T>(op: () => Promise<T>): Promise<T> {
  const nextPromise = activeSdkOperationPromise
    .catch(() => {}) // Un fallo en operación previa no debe bloquear operaciones subsiguientes
    .then(() => op());

  activeSdkOperationPromise = nextPromise.then(() => {}, () => {});
  return nextPromise;
}

>>>>>>> origin/feature/danny-desarrollo
=======
// Contador global incremental para sesiones de Izipay (garantiza unicidad entre diferentes montajes)
let globalSessionSequence = 0;

>>>>>>> origin/feature/danny-desarrollo
=======
>>>>>>> Stashed changes
export const CheckoutModal: React.FC<CheckoutModalProps> = ({
  isOpen,
  onClose,
  playbook,
  items,
}) => {
  const selectedItems = React.useMemo(() => {
    if (items && items.length > 0) {
      return [...new Map(items.map((item) => [item.programId, item])).values()];
    }
    if (playbook) return [playbook];
    return [];
  }, [items, playbook]);

  const activePlaybook = selectedItems[0] || playbook || null;
  const verificacionLocal = selectedItems.some(item => item.verificacionTransferencia === true);
  const programaNoDisponible = selectedItems.find((item) => !isPlaybookPurchasable(item));
  const compraHabilitada = selectedItems.length > 0 && !programaNoDisponible;
  const isPracticeOrder = selectedItems.length > 0 && selectedItems.every((item) =>
    (item.origin === 'SAMPLE' || item.isSample === true || item.isDemo === true ||
      (typeof item.id === 'string' && item.id.startsWith('sample-'))) &&
      Number.isInteger(item.programId) && item.programId >= 1001 && item.programId <= 1006
  );
  const selectionKey = React.useMemo(() => {
    return storeService.resolveTargetKey(selectedItems.map((p) => p.programId));
  }, [selectedItems]);
  const { user } = useAuth();
  const clienteId = isOpen && isPracticeOrder && user?.rol === 'ESTUDIANTE' ? user.id : null;
  const [clienteHabilitado, setClienteHabilitado] = useState<number | null>(null);

  useEffect(() => {
    setClienteHabilitado(null);
    if (clienteId === null) return;
    const controller = new AbortController();
    compraClientePruebaService.habilitada(controller.signal).then(habilitada => {
      if (!controller.signal.aborted && habilitada) setClienteHabilitado(clienteId);
    }).catch(() => {});
    return () => controller.abort();
  }, [clienteId]);

  const checkoutCliente = clienteId !== null && clienteId === clienteHabilitado;

  const [nombreCompleto, setNombreCompleto] = useState('');
  const [email, setEmail] = useState('');
  const [telefono, setTelefono] = useState('');
  const [tipoComprobante, setTipoComprobante] = useState<'BOLETA' | 'FACTURA'>('BOLETA');
  const [numeroDocumento, setNumeroDocumento] = useState('');
  const [razonSocial, setRazonSocial] = useState('');
  const [paymentMethod, setPaymentMethod] = useState<PaymentMethod>('TRANSFERENCIA');
  const [izipayDisponible, setIzipayDisponible] = useState(false);
  const [errorMetodos, setErrorMetodos] = useState(false);
  const [revisionMetodos, setRevisionMetodos] = useState(0);

  useEffect(() => {
    if (!isOpen) return;
    let vigente = true;
    setIzipayDisponible(false);
    setErrorMetodos(false);
    setPaymentMethod('TRANSFERENCIA');
    storeService.obtenerMetodosPago().then((estado) => {
      if (vigente) setIzipayDisponible(estado.izipayDisponible);
    }).catch(() => {
      if (vigente) setErrorMetodos(true);
    });
    return () => { vigente = false; };
  }, [isOpen, revisionMetodos]);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [errorMessage, setErrorMessage] = useState('');
  const [copiedKey, setCopiedKey] = useState<string | null>(null);
  const [demoCompletedWith, setDemoCompletedWith] = useState<string | null>(null);

<<<<<<< Updated upstream
<<<<<<< HEAD
=======
  // Cuentas bancarias configurables desde el backend
  const [cuentasBancarias, setCuentasBancarias] = useState<CuentaBancariaAprobada[]>([]);
  const [cargandoCuentas, setCargandoCuentas] = useState(false);

  // Estado posterior al registro de orden manual
  const [ordenRegistradaCodigo, setOrdenRegistradaCodigo] = useState<string | null>(null);
  const [, setOrdenRegistradaMetodo] = useState<string | null>(null);
  const [ordenEsPractica, setOrdenEsPractica] = useState(false);
  useEffect(() => { if (ordenRegistradaCodigo?.startsWith('LOCAL-')) setOrdenEsPractica(true); }, [ordenRegistradaCodigo]);

  // Estado para formulario incrustado de izipay Online y ciclo de vida de Krypton SDK
  const [izipayData, setIzipayData] = useState<{
    formToken: string;
    publicKey?: string;
    codigoOrden?: string;
  } | null>(null);
  const [izipaySdkLoading, setIzipaySdkLoading] = useState(false);
  const [izipayFormReady, setIzipayFormReady] = useState(false);
  const [izipaySdkError, setIzipaySdkError] = useState<string | null>(null);
  const [izipayVerifying, setIzipayVerifying] = useState(false);
  const submissionLockRef = useRef(false);

  // Ciclo de vida explícito para sesiones y listeners de pasarela izipay (Krypton SDK)
  const instanceIdRef = useRef<string>(`modal_${Math.random().toString(36).substring(2, 10)}`);
  const isMountedRef = useRef<boolean>(true);
  const activeOrderCodeRef = useRef<string | null>(null);
  const activeSessionIdRef = useRef<string | null>(null);
  const formReadyRef = useRef<boolean>(false);
  const generationRef = useRef<number>(0);

  // Generador de identificadores de sesión globalmente únicos entre distintos montajes
  const generateUniqueSessionId = useCallback((orderCode: string, instanceId: string): string => {
    const seq = ++globalSessionSequence;
    const timestamp = Date.now();
    const rand = Math.random().toString(36).substring(2, 9);
    return `izi_sess_${seq}_${timestamp}_${rand}_${instanceId}_${orderCode || 'sin_orden'}`;
  }, []);

  // Coordinación asíncrona de limpieza: garantiza propiedad global antes de modificar el SDK
  const coordinateAsyncCleanup = useCallback((sessionIdToClean: string | null) => {
    if (!sessionIdToClean) return;

    // Si la sesión a limpiar era la solicitada activa globalmente, liberarla
    const ownership = getGlobalSdkOwnership();
    if (ownership.activeRequestedSessionId === sessionIdToClean) {
      ownership.activeRequestedSessionId = null;
    }

    enqueueSdkOperation(async () => {
      const globalState = getGlobalSdkOwnership();

      // 1. Si otra sesión ya está solicitada o activa (inter o intra-instancia), no interferir
      if (globalState.activeRequestedSessionId !== null && globalState.activeRequestedSessionId !== sessionIdToClean) {
        return;
      }

      // 2. Si el SDK posee recursos que pertenecen a otra sesión propietaria, no borrarlos
      if (globalState.activeOwnerSessionId !== null && globalState.activeOwnerSessionId !== sessionIdToClean) {
        return;
      }

      // 3. Comprobar referencia local si la instancia aún está montada
      if (activeSessionIdRef.current !== null && activeSessionIdRef.current !== sessionIdToClean) {
        return;
      }

      // 4. Limpieza del coordinador global: solo si pertenece a sessionIdToClean
      if (typeof window !== 'undefined') {
        const coord = (window as any).__krCoordinator;
        if (coord && coord.sessionId === sessionIdToClean) {
          (window as any).__krCoordinator = null;
        }
      }

      // 5. En este punto, no hay otra sesión solicitada ni propietaria.
      // O bien sessionIdToClean es la dueña, o son recursos huérfanos que le pertenecían.
      if (typeof window !== 'undefined') {
        const KR = (window as any).KR;
        if (KR) {
          if (typeof KR.removeForms === 'function') {
            await KR.removeForms();
          } else if (typeof KR.removeEventCallbacks === 'function') {
            await KR.removeEventCallbacks();
          }
        }
      }

      // Si sessionIdToClean era la dueña registrada, liberar la propiedad
      if (globalState.activeOwnerSessionId === sessionIdToClean) {
        globalState.activeOwnerSessionId = null;
        globalState.ownerInstanceId = null;
      }
    }).catch((err) => {
      console.warn('Advertencia en limpieza coordinada de pasarela izipay:', err);
    });
  }, []);

  useEffect(() => {
    isMountedRef.current = true;
    return () => {
      isMountedRef.current = false;
      generationRef.current += 1;
      const sessToClean = activeSessionIdRef.current;
      activeSessionIdRef.current = null;
      activeOrderCodeRef.current = null;
      formReadyRef.current = false;
      if (typeof window !== 'undefined') {
        const coord = (window as any).__krCoordinator;
        if (coord && (!coord.sessionId || coord.sessionId === sessToClean || coord.ownerId === instanceIdRef.current)) {
          (window as any).__krCoordinator = null;
        }
      }
      coordinateAsyncCleanup(sessToClean);
    };
  }, [coordinateAsyncCleanup]);

  // Al cerrar la modal, invalidar la sesión activa y limpiar formularios
  useEffect(() => {
    if (!isOpen) {
      generationRef.current += 1;
      const sessToClean = activeSessionIdRef.current;
      activeSessionIdRef.current = null;
      activeOrderCodeRef.current = null;
      formReadyRef.current = false;
      setIzipayFormReady(false);
      if (typeof window !== 'undefined') {
        const coord = (window as any).__krCoordinator;
        if (coord && (!coord.sessionId || coord.sessionId === sessToClean || coord.ownerId === instanceIdRef.current)) {
          (window as any).__krCoordinator = null;
        }
      }
      coordinateAsyncCleanup(sessToClean);
      setIzipayData(null);
      setIzipaySdkError(null);
      setIzipaySdkLoading(false);
      setIzipayVerifying(false);
      setErrorMessage('');
    }
  }, [isOpen, coordinateAsyncCleanup]);

  const getBuyerScope = (): string => {
    return storeService.getBuyerScope(user, email);
  };

  useEffect(() => {
    storeService.clearSandboxCheckoutIntents();
  }, []);

  const getIdempotencyKey = (): string => {
    if (selectedItems.length === 0) return '';
    const scope = getBuyerScope();
    return storeService.getOrCreateIdempotencyKey(scope, selectionKey);
  };

  const initKryptonSdk = useCallback(async () => {
    if (!isOpen || !izipayData || !izipayData.formToken || !izipayData.publicKey) return;

    setIzipaySdkError(null);
    setIzipaySdkLoading(true);
    setIzipayFormReady(false);
    formReadyRef.current = false;

    const sessionOrderCode = izipayData.codigoOrden || '';
    const currentSessionId = generateUniqueSessionId(sessionOrderCode, instanceIdRef.current);
    activeSessionIdRef.current = currentSessionId;
    activeOrderCodeRef.current = sessionOrderCode;
    const currentGen = ++generationRef.current;

    // Registrar sesión como globalmente solicitada
    const ownership = getGlobalSdkOwnership();
    ownership.activeRequestedSessionId = currentSessionId;
    ownership.ownerInstanceId = instanceIdRef.current;

    const isSessionActive = () => {
      const globalState = getGlobalSdkOwnership();
      return (
        isMountedRef.current &&
        isOpen &&
        activeSessionIdRef.current === currentSessionId &&
        globalState.activeRequestedSessionId === currentSessionId
      );
    };

    // Callback de error con aislamiento estricto por sesión
    const handleSessionError = (ev: any) => {
      if (!isSessionActive()) return;
      const eventOrderId = ev?.orderId || 
                           ev?.orderDetails?.orderId || 
                           ev?.clientAnswer?.orderDetails?.orderId || 
                           ev?.clientAnswer?.orderId;
      if (eventOrderId && typeof eventOrderId === 'string' && eventOrderId.trim() && eventOrderId.trim() !== sessionOrderCode) {
        return;
      }
      const msg = ev?.errorMessage || 'Ocurrió un error al procesar el pago con la pasarela.';
      setIzipaySdkError(msg);
      setIzipayVerifying(false);
    };

    // Callback de submit con verificación de orden y backend
    const handleSessionSubmit = (paymentData: any) => {
      if (!isSessionActive() || !formReadyRef.current) return false;
      const paidOrderId = paymentData?.orderId || 
                          paymentData?.orderDetails?.orderId || 
                          paymentData?.clientAnswer?.orderDetails?.orderId ||
                          paymentData?.clientAnswer?.orderId;

      if (!paidOrderId || typeof paidOrderId !== 'string' || !paidOrderId.trim()) {
        console.warn('Evento de pago descartado: no contiene identificador de orden.');
        return false;
      }

      if (paidOrderId.trim() !== sessionOrderCode) {
        console.warn('Evento de pago descartado: no coincide con la orden activa actual.', {
          esperado: sessionOrderCode,
          recibido: paidOrderId,
        });
        return false;
      }

      setIzipayVerifying(true);
      window.location.href = `/pago-exitoso?orden=${encodeURIComponent(sessionOrderCode)}`;
      return false;
    };

    // Publicar coordinador activo de inmediato para inspección externa e interoperabilidad
    if (typeof window !== 'undefined') {
      (window as any).__krCoordinator = {
        ownerId: instanceIdRef.current,
        sessionId: currentSessionId,
        generation: currentGen,
        activeOrderCode: sessionOrderCode,
        isMounted: isSessionActive,
        isReady: () => isSessionActive() && formReadyRef.current,
        onError: handleSessionError,
        onSubmit: handleSessionSubmit,
        cleanup: () => coordinateAsyncCleanup(currentSessionId),
      };
    }

    try {
      // 1. Cargar script centralizado (o esperar si ya está cargando)
      if (!isSessionActive()) return;
      await loadKryptonClientScript(izipayData.publicKey);
      if (!isSessionActive()) return;

      // 2. Coordinar operaciones en cola para el SDK global
      await enqueueSdkOperation(async () => {
        if (!isSessionActive()) return;

        const KR = (window as any).KR;
        if (!KR) {
          throw new Error('SDK de izipay (KR) no disponible tras la carga del script.');
        }

        // Limpieza previa si existen recursos de otra sesión anterior
        if (typeof KR.removeForms === 'function') {
          await KR.removeForms();
        } else if (typeof KR.removeEventCallbacks === 'function') {
          await KR.removeEventCallbacks();
        }

        // Comprobar vigencia tras esperar la limpieza
        if (!isSessionActive()) return;

        // Configurar el nuevo token
        await KR.setFormToken(izipayData.formToken);

        // Comprobar vigencia tras setFormToken
        if (!isSessionActive()) return;

        // Renderizar el formulario mediante renderElements
        if (typeof KR.renderElements === 'function') {
          await KR.renderElements();
        }

        // Comprobar vigencia tras renderElements
        if (!isSessionActive()) return;

        // Registrar callbacks de evento vinculados a esta sesión
        if (typeof KR.onError === 'function') {
          await KR.onError(handleSessionError);
        }
        if (typeof KR.onSubmit === 'function') {
          await KR.onSubmit(handleSessionSubmit);
        }

        // Comprobar vigencia tras registrar callbacks
        if (!isSessionActive()) return;

        // Registrar como sesión propietaria activa globalmente
        const currentOwnership = getGlobalSdkOwnership();
        currentOwnership.activeOwnerSessionId = currentSessionId;
        currentOwnership.ownerInstanceId = instanceIdRef.current;

        formReadyRef.current = true;
        setIzipayFormReady(true);
        setIzipaySdkLoading(false);
      });
    } catch (err: any) {
      if (!isSessionActive()) return;
      const detail = err?.message ? `: ${err.message}` : '';
      const msg = `No se pudo inicializar el formulario seguro de izipay${detail}. Por favor reintente.`;
      setIzipaySdkError(msg);
      setIzipaySdkLoading(false);
    }
  }, [
    izipayData,
    isOpen,
    generateUniqueSessionId,
    coordinateAsyncCleanup,
  ]);

  // Inicializar o re-inicializar el formulario de izipay cuando llegue el token
  useEffect(() => {
    if (izipayData && izipayData.formToken && izipayData.publicKey) {
      initKryptonSdk();
    }
  }, [izipayData, initKryptonSdk]);

  useEffect(() => {
    const sessToClean = activeSessionIdRef.current;
    activeSessionIdRef.current = null;
    activeOrderCodeRef.current = null;
    if (typeof window !== 'undefined') {
      const coord = (window as any).__krCoordinator;
      if (coord && (!coord.sessionId || coord.sessionId === sessToClean || coord.ownerId === instanceIdRef.current)) {
        (window as any).__krCoordinator = null;
      }
    }
    coordinateAsyncCleanup(sessToClean);
    setIzipayData(null);
    setIzipaySdkError(null);
    setIzipaySdkLoading(false);
    setIzipayVerifying(false);
  }, [selectionKey, coordinateAsyncCleanup]);

  const handleStartNewOrder = () => {
    storeService.clearCheckoutIntent(getBuyerScope(), selectionKey);
    generationRef.current += 1;
    const sessToClean = activeSessionIdRef.current;
    activeSessionIdRef.current = null;
    activeOrderCodeRef.current = null;
    formReadyRef.current = false;
    setIzipayFormReady(false);
    if (typeof window !== 'undefined') {
      const coord = (window as any).__krCoordinator;
      if (coord && (!coord.sessionId || coord.sessionId === sessToClean || coord.ownerId === instanceIdRef.current)) {
        (window as any).__krCoordinator = null;
      }
    }
    coordinateAsyncCleanup(sessToClean);
    setOrdenRegistradaCodigo(null);
    setOrdenRegistradaMetodo(null);
    setOrdenEsPractica(false);
    setIzipayData(null);
    setIzipaySdkError(null);
    setIzipaySdkLoading(false);
    setIzipayVerifying(false);
    setErrorMessage('');
  };

>>>>>>> origin/feature/danny-desarrollo
=======
>>>>>>> Stashed changes
  // Auto-completar datos si el usuario ya tiene sesión iniciada
  useEffect(() => {
    if (user) {
      if (user.nombre) {
        setNombreCompleto(user.nombre);
      }
      if (user.email) {
        setEmail(user.email);
      }
    }
  }, [user, isOpen]);

  useEffect(() => {
<<<<<<< Updated upstream
    if (isOpen && selectedItems.length > 0) {
      setErrorMessage('');
      setCargandoCuentas(true);

      storeService
        .obtenerCuentasBancarias()
        .then((cuentas) => {
          setCuentasBancarias(cuentas || []);
        })
        .catch((err) => {
          setCuentasBancarias([]);
          setErrorMessage(
            err.response?.data?.message ||
              err.response?.data?.error ||
              'No se pudieron cargar los destinos bancarios oficiales. Intenta nuevamente.'
          );
        })
        .finally(() => {
          setCargandoCuentas(false);
        });
    }
  }, [isOpen, selectionKey]);

  // Recuperar órdenes solo para la identidad actual del comprador.
  useEffect(() => {
    if (!isOpen || selectedItems.length === 0) return;

    const scope = getBuyerScope();
    const existingIntent = storeService.getCheckoutIntent(scope, selectionKey);
    if (!verificacionLocal && existingIntent?.codigoOrden?.startsWith('LOCAL-')) {
      storeService.clearCheckoutIntent(scope, selectionKey);
      setOrdenRegistradaCodigo(null);
      setOrdenRegistradaMetodo(null);
      setOrdenEsPractica(false);
      return;
    }
    if (existingIntent) {
      if (existingIntent.email) setEmail(existingIntent.email);
      if (existingIntent.nombreCompleto) setNombreCompleto(existingIntent.nombreCompleto);
      if (existingIntent.telefono) setTelefono(existingIntent.telefono);
      if (existingIntent.numeroDocumento) setNumeroDocumento(existingIntent.numeroDocumento);
      if (existingIntent.tipoComprobante) setTipoComprobante(existingIntent.tipoComprobante);
      if (existingIntent.nombreFacturacion) setRazonSocial(existingIntent.nombreFacturacion);
      if (existingIntent.codigoOrden) {
        setOrdenRegistradaCodigo(existingIntent.codigoOrden);
        setOrdenRegistradaMetodo(existingIntent.metodoPago || null);
        setOrdenEsPractica(existingIntent.metodoPago === 'Orden de práctica');
      }
    } else {
      setOrdenRegistradaCodigo(null);
      setOrdenRegistradaMetodo(null);
    }
<<<<<<< HEAD
  }, [isOpen, playbook, user, email]);
>>>>>>> origin/feature/danny-desarrollo
=======
  }, [isOpen, selectionKey, user, email, verificacionLocal]);
>>>>>>> origin/feature/danny-desarrollo
=======
    setDemoCompletedWith(null);
    setErrorMessage('');
  }, [playbook?.id, isOpen]);
>>>>>>> Stashed changes

  if (!isOpen || selectedItems.length === 0 || !activePlaybook) return null;

<<<<<<< Updated upstream
  const getCalculatedPrice = (): number => {
    return selectedItems.reduce((acc, it) => {
      if (typeof it.price === 'number' && Number.isFinite(it.price) && it.price >= 0) {
        return acc + it.price;
      }
      return acc;
    }, 0);
  };

<<<<<<< HEAD
<<<<<<< HEAD
  const priceUsd = getPrice();
  const pricePen = Math.round(priceUsd * 3.75);
=======
  const priceAmount = getPrice();
  const priceCurrency = playbook.currency || 'USD';
>>>>>>> origin/feature/danny-desarrollo
=======
  const priceAmount = getCalculatedPrice();
  const priceCurrency = activePlaybook.currency?.trim().toUpperCase() || '';
>>>>>>> origin/feature/danny-desarrollo
=======
  const getPrice = (): number => {
    if (playbook.tier === 'ENTERPRISE') return 950;
    if (playbook.tier === 'ADVANCED') return 899;
    return 799;
  };

  const priceUsd = getPrice();
  const pricePen = Math.round(priceUsd * 3.75);
>>>>>>> Stashed changes

  const handleDocumentoChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const valor = e.target.value.replace(/\D/g, '');
    const maxLen = tipoComprobante === 'BOLETA' ? 8 : 11;
    if (valor.length <= maxLen) {
      setNumeroDocumento(valor);
    }
  };

  const handleCopy = (text: string, key: string) => {
    navigator.clipboard.writeText(text);
    setCopiedKey(key);
    setTimeout(() => setCopiedKey(null), 2500);
  };

  const validateFields = (): boolean => {
    setErrorMessage('');

    if (!nombreCompleto.trim() || nombreCompleto.trim().length < 3) {
      setErrorMessage('Ingresa tus nombres y apellidos para identificar tu inscripción.');
      return false;
    }

    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailRegex.test(email.trim())) {
      setErrorMessage('Por favor indícanos un correo electrónico válido para enviarte tus credenciales de acceso.');
      return false;
    }

    if (isPracticeOrder) return true;

    if (tipoComprobante === 'BOLETA') {
      if (numeroDocumento.length !== 8) {
        setErrorMessage('El DNI debe contener exactamente 8 dígitos.');
        return false;
      }
    } else {
      if (numeroDocumento.length !== 11) {
        setErrorMessage('El RUC de la empresa debe contener exactamente 11 dígitos.');
        return false;
      }
      if (!razonSocial.trim() || razonSocial.trim().length < 3) {
        setErrorMessage('Por favor ingresa la Razón Social de la empresa para la factura deducible.');
        return false;
      }
    }

    return true;
  };

  const handleSubmitIzipay = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!compraHabilitada) {
      setErrorMessage(getUnpurchasableReason(programaNoDisponible));
      return;
    }
    if (!izipayDisponible) {
      setErrorMessage('El pago con tarjeta no está disponible. Selecciona una transferencia bancaria disponible.');
      return;
    }
    if (!validateFields()) return;
<<<<<<< Updated upstream
<<<<<<< HEAD
<<<<<<< HEAD
=======
    const parsedId = Number(playbook.id);
    if (!playbook.id || isNaN(parsedId) || parsedId <= 0 || !Number.isInteger(parsedId)) {
      setErrorMessage('El programa seleccionado no es válido o no está disponible para compra.');
      return;
    }
    if (isSubmitting) return;
>>>>>>> origin/feature/danny-desarrollo
=======
    const invalidItem = selectedItems.find(
      (p) => !Number.isInteger(p.programId) || p.programId <= 0
    );
    if (invalidItem) {
      setErrorMessage('El programa seleccionado no es válido o no está disponible para compra.');
      return;
    }
    if (isSubmitting || submissionLockRef.current) return;
>>>>>>> origin/feature/danny-desarrollo
=======
>>>>>>> Stashed changes

    submissionLockRef.current = true;
    setIsSubmitting(true);
    setErrorMessage('');

    if (playbook.isDemo) {
      window.setTimeout(() => {
        setDemoCompletedWith('Tarjeta · simulación');
        setIsSubmitting(false);
      }, 550);
      return;
    }

    try {
<<<<<<< Updated upstream
      const scope = getBuyerScope();
      const key = getIdempotencyKey();
      const isGuest = !user || !user.id;
      let guestToken: string | undefined = undefined;

      if (isGuest) {
        guestToken = await storeService.getOrCreateGuestSession(email.trim(), scope, selectionKey);
        if (!guestToken || guestToken.trim().length === 0) {
          throw new Error('No se pudo establecer una sesión de compra segura. Por favor intente nuevamente.');
        }
      }

      // Persistir estado de intención y credencial criptográfica ANTES del envío a la red
      storeService.saveCheckoutIntent({
        claveIdempotencia: key,
        programId: activePlaybook.programId,
        targetKey: selectionKey,
        programaIds: selectedItems.map((p) => p.programId),
        buyerScope: scope,
        email: email.trim(),
        nombreCompleto: nombreCompleto.trim(),
        tipoComprobante,
        numeroDocumento: numeroDocumento.trim(),
        nombreFacturacion: tipoComprobante === 'FACTURA' ? razonSocial.trim() : nombreCompleto.trim(),
        metodoPago: 'IZIPAY',
        guestSessionToken: guestToken,
        status: 'PENDIENTE',
        createdAt: Date.now(),
      }, selectionKey);

=======
>>>>>>> Stashed changes
      const response = await storeService.createCheckoutSession({
        programaIds: selectedItems.map((p) => p.programId),
        programaTitulo: selectedItems.length === 1 ? activePlaybook.title : selectedItems.map((p) => p.title).join(', '),
        email: email.trim(),
        nombreCompleto: nombreCompleto.trim(),
        telefono: telefono.trim(),
        tipoComprobante,
        numeroDocumento: numeroDocumento.trim(),
        nombreFacturacion: tipoComprobante === 'FACTURA' ? razonSocial.trim() : nombreCompleto.trim(),
        metodoPago: 'IZIPAY',
      });

<<<<<<< Updated upstream
      if (!isMountedRef.current || !isOpen) return;

      if (response.formToken) {
        if (!response.publicKey || !response.publicKey.trim()) {
          throw new Error('Respuesta de checkout incompleta: la pasarela no suministró la clave pública requerida.');
        }
        setIzipayData({
          formToken: response.formToken,
          publicKey: response.publicKey,
          codigoOrden: response.codigoOrden,
        });
      } else if (response.checkoutUrl || response.stripeCheckoutUrl) {
        window.location.href = response.checkoutUrl || response.stripeCheckoutUrl!;
=======
      const targetUrl = response.checkoutUrl || response.stripeCheckoutUrl;
      if (targetUrl) {
        window.location.href = targetUrl;
>>>>>>> Stashed changes
      } else {
        throw new Error('No se pudo generar la sesión de pago con izipay Online');
      }
    } catch (err: any) {
      setErrorMessage(
        err.response?.data?.message ||
          err.response?.data?.error ||
          err.message ||
          'Ocurrió un inconveniente al conectar con la pasarela izipay. Por favor intenta de nuevo o escríbenos por WhatsApp.'
      );
<<<<<<< Updated upstream
    } finally {
      submissionLockRef.current = false;
=======
>>>>>>> Stashed changes
      setIsSubmitting(false);
    }
  };

  const handleWhatsAppConfirmation = async (methodName: string) => {
    if (!validateFields()) return;

    if (playbook.isDemo) {
      setDemoCompletedWith(`${methodName} · simulación`);
      return;
    }

    // Registrar intención de orden en storage
    try {
      await storeService.createCheckoutSession({
<<<<<<< Updated upstream
=======
  const handleManualOrderRegistration = async (metodoTecnico: 'TRANSFERENCIA' | 'YAPE' | 'PLIN', nombreVisible: string) => {
    if (isPracticeOrder) {
      if (!validateFields() || isSubmitting || submissionLockRef.current) return;
      submissionLockRef.current = true;
      setIsSubmitting(true);
      setErrorMessage('');
      try {
        const scope = getBuyerScope();
        const key = getIdempotencyKey();
        storeService.saveCheckoutIntent({
          claveIdempotencia: key,
          programId: activePlaybook.programId,
          targetKey: selectionKey,
          programaIds: selectedItems.map((item) => item.programId),
          buyerScope: scope,
          email: email.trim(),
          telefono: telefono.trim() || undefined,
          nombreCompleto: nombreCompleto.trim(),
          tipoComprobante,
          numeroDocumento: numeroDocumento.trim(),
          nombreFacturacion: tipoComprobante === 'FACTURA' ? razonSocial.trim() : nombreCompleto.trim(),
          metodoPago: 'Orden de práctica',
          status: 'PENDIENTE',
          createdAt: Date.now(),
        }, selectionKey);
        const response = await storeService.crearOrdenPractica({
          claveIdempotencia: key,
          nombre: nombreCompleto.trim(),
          email: email.trim(),
          telefono: telefono.trim() || undefined,
          programas: selectedItems.map((item) => ({ id: item.programId, titulo: item.title })),
        });
        storeService.saveCheckoutIntent({
          claveIdempotencia: key,
          programId: activePlaybook.programId,
          targetKey: selectionKey,
          programaIds: selectedItems.map((item) => item.programId),
          buyerScope: scope,
          email: email.trim(),
          telefono: telefono.trim() || undefined,
          nombreCompleto: nombreCompleto.trim(),
          tipoComprobante,
          numeroDocumento: numeroDocumento.trim(),
          nombreFacturacion: tipoComprobante === 'FACTURA' ? razonSocial.trim() : nombreCompleto.trim(),
          metodoPago: 'Orden de práctica',
          codigoOrden: response.codigoOrden,
          status: 'REGISTRADA',
          createdAt: Date.now(),
        }, selectionKey);
        setOrdenRegistradaCodigo(response.codigoOrden);
        setOrdenRegistradaMetodo('Orden de práctica');
        setOrdenEsPractica(true);
      } catch (err: any) {
        setErrorMessage(err.response?.data?.message || err.response?.data?.error || err.message || 'No se pudo registrar la inscripción de práctica.');
      } finally {
        submissionLockRef.current = false;
        setIsSubmitting(false);
      }
      return;
    }
    if (!compraHabilitada) {
      setErrorMessage(getUnpurchasableReason(programaNoDisponible));
      return;
    }
    if (metodoTecnico === 'TRANSFERENCIA' && (cargandoCuentas || cuentasActivas.length === 0)) {
      setErrorMessage('No hay una cuenta bancaria disponible para la moneda de esta compra. Contacta con admisiones.');
      return;
    }
    if (!validateFields()) return;
    const invalidItem = selectedItems.find(
      (p) => !Number.isInteger(p.programId) || p.programId <= 0
    );
    if (invalidItem) {
      setErrorMessage('El programa seleccionado no es válido o no está disponible para compra.');
      return;
    }
    if (isSubmitting || submissionLockRef.current) return;

    submissionLockRef.current = true;
    setIsSubmitting(true);
    setErrorMessage('');

    try {
      const scope = getBuyerScope();
      const key = getIdempotencyKey();
      const isGuest = !user || !user.id;
      let guestToken: string | undefined = undefined;

      if (isGuest) {
        guestToken = await storeService.getOrCreateGuestSession(email.trim(), scope, selectionKey);
        if (!guestToken || guestToken.trim().length === 0) {
          throw new Error('No se pudo establecer una sesión de compra segura. Por favor intente nuevamente.');
        }
      }

      // Persistir estado de intención previo al envío a la red
      storeService.saveCheckoutIntent({
        claveIdempotencia: key,
        programId: activePlaybook.programId,
        targetKey: selectionKey,
        programaIds: selectedItems.map((p) => p.programId),
        buyerScope: scope,
        email: email.trim(),
        nombreCompleto: nombreCompleto.trim(),
        tipoComprobante,
        numeroDocumento: numeroDocumento.trim(),
        nombreFacturacion: tipoComprobante === 'FACTURA' ? razonSocial.trim() : nombreCompleto.trim(),
        metodoPago: nombreVisible,
        guestSessionToken: guestToken,
        status: 'PENDIENTE',
        createdAt: Date.now(),
      }, selectionKey);

      const response = await storeService.createCheckoutSession({
<<<<<<< HEAD
>>>>>>> origin/feature/danny-desarrollo
=======
>>>>>>> Stashed changes
        programaIds: [playbook.programId],
        programaTitulo: playbook.title,
=======
        programaIds: selectedItems.map((p) => p.programId),
        programaTitulo: selectedItems.length === 1 ? activePlaybook.title : selectedItems.map((p) => p.title).join(', '),
>>>>>>> origin/feature/danny-desarrollo
        email: email.trim(),
        nombreCompleto: nombreCompleto.trim(),
        telefono: telefono.trim(),
        tipoComprobante,
        numeroDocumento: numeroDocumento.trim(),
        nombreFacturacion: tipoComprobante === 'FACTURA' ? razonSocial.trim() : nombreCompleto.trim(),
        metodoPago: methodName,
      });
    } catch {
      // Continuar con apertura de WhatsApp incluso en modo desconectado
    }

    const message = `¡Hola Lysandri! He solicitado mi matrícula en el programa ejecutivo:\n\n` +
      `Programa: *${playbook.title}*\n` +
      `Método de pago: *${methodName}*\n` +
      `Monto: $${priceUsd} USD (S/ ${pricePen.toLocaleString('es-PE')} PEN)\n\n` +
      `Datos de inscripción:\n` +
      `- *Nombres:* ${nombreCompleto.trim()}\n` +
      `- *Correo:* ${email.trim()}\n` +
      `- *Teléfono:* ${telefono.trim() || 'No especificado'}\n` +
      `- *Comprobante Solicitado:* ${tipoComprobante} (${numeroDocumento.trim()})\n` +
      (tipoComprobante === 'FACTURA' && razonSocial.trim() ? `- *Razón Social:* ${razonSocial.trim()}\n` : '') +
      `\nAdjunto el comprobante de pago para la activación de mis credenciales en el Campus Virtual Moodle.`;
<<<<<<< Updated upstream
=======
        metodoPago: metodoTecnico,
        verificacionLocal,
        claveIdempotencia: key,
        guestSessionToken: guestToken,
      });

      if (!response || !response.codigoOrden) {
        throw new Error('El servidor no retornó un código de orden válido para el registro manual.');
      }

      // Persistir código de orden confirmado para recuperación tras recarga o reintentos
      storeService.saveCheckoutIntent({
        claveIdempotencia: key,
        programId: activePlaybook.programId,
        targetKey: selectionKey,
        programaIds: selectedItems.map((p) => p.programId),
        buyerScope: scope,
        email: email.trim(),
        nombreCompleto: nombreCompleto.trim(),
        tipoComprobante,
        numeroDocumento: numeroDocumento.trim(),
        nombreFacturacion: tipoComprobante === 'FACTURA' ? razonSocial.trim() : nombreCompleto.trim(),
        metodoPago: nombreVisible,
        codigoOrden: response.codigoOrden,
        guestSessionToken: response.guestSessionToken || guestToken,
        status: 'REGISTRADA',
        createdAt: Date.now(),
      }, selectionKey);

      setOrdenRegistradaCodigo(response.codigoOrden);
      setOrdenRegistradaMetodo(nombreVisible);
      setOrdenEsPractica(response.verificacionLocal === true);
    } catch (err: any) {
      // Bloquear estrictamente la apertura de WhatsApp si no hay orden confirmada por backend
      const mensaje =
        err.response?.data?.message ||
        err.response?.data?.error ||
        err.message ||
        'No se pudo registrar la orden en el servidor. Por favor intenta de nuevo.';
      setErrorMessage(mensaje);
    } finally {
      submissionLockRef.current = false;
      setIsSubmitting(false);
    }
  };

  const voucherMessage = `Hola, soy ${nombreCompleto.trim()}. Quisiera enviar mi comprobante de transferencia para ${selectedItems.map(p => p.title).join(', ')}.\n\n` +
    `Orden: ${ordenRegistradaCodigo}\nImporte de la orden: ${priceAmount} ${priceCurrency}\n\n` +
    '¿Podrían revisar el abono y confirmarme cuando el pago esté validado? Gracias.';

<<<<<<< HEAD
    const message =
      `¡Hola Lysandri! He registrado mi orden de matrícula:\n\n` +
      `📋 *Código de Orden:* ${ordenRegistradaCodigo}\n` +
      `🎓 *Programa:* ${playbook.title}\n` +
      `💳 *Método de Pago:* ${ordenRegistradaMetodo || 'Transferencia Bancaria'}\n` +
      `💵 *Monto:* ${priceAmount} ${priceCurrency}\n\n` +
      `📌 *Datos del Titular / Comprobante:*\n` +
      `- *Nombres:* ${nombreCompleto.trim()}\n` +
      `- *Correo:* ${email.trim()}\n` +
      `- *Teléfono:* ${telefono.trim() || 'No especificado'}\n` +
      `- *Comprobante:* ${tipoComprobante} (${numeroDocumento.trim()})\n` +
      (tipoComprobante === 'FACTURA' && razonSocial.trim() ? `- *Razón Social:* ${razonSocial.trim()}\n` : '') +
      `\nAdjunto mi comprobante de abono bancario para la verificación de nuestro equipo administrativo y posterior activación de credenciales en Moodle.`;
>>>>>>> origin/feature/danny-desarrollo
=======
>>>>>>> Stashed changes

    window.open(`https://wa.me/51941238905?text=${encodeURIComponent(message)}`, '_blank');
  };


  return (
    <div className="lx-checkout-shell">
      <button className="lx-checkout-backdrop" type="button" aria-label="Cerrar pago" onClick={onClose} />
      <section className="lx-checkout-dialog" role="dialog" aria-modal="true" aria-labelledby="checkout-title">
        <header className="lx-checkout-header">
          <div className="lx-checkout-course"><h2 id="checkout-title">{playbook.title}</h2></div>
          <div className="lx-checkout-price"><strong>S/ {pricePen.toLocaleString('es-PE')}</strong><span>${priceUsd} USD</span></div>
          <button type="button" onClick={onClose} className="lx-checkout-close" aria-label="Cerrar"><X size={19} /></button>
        </header>
        {playbook.isDemo && <p role="note" className="lx-checkout-footnote" style={{ margin: '0.75rem 1.5rem 0', color: '#49c9e8' }}>Modo de prueba: puedes completar el flujo; no se procesará ningún pago ni matrícula.</p>}
        {demoCompletedWith && <div role="status" className="lx-checkout-error" style={{ margin: '1rem 1.5rem 0', borderColor: '#1b9b78', color: '#a8f0d7' }}><Check size={18} /><span>Compra de demostración completada con {demoCompletedWith}. No se realizó ningún cobro ni matrícula real.</span></div>}
        <form className="lx-checkout-body" onSubmit={handleSubmitIzipay}>
          <section className="lx-checkout-section" aria-labelledby="checkout-data-heading">
            <div className="lx-section-heading"><div><h3 id="checkout-data-heading">Tus datos</h3><p>Para emitir tu comprobante y habilitar el acceso.</p></div></div>
            <div className="lx-fields-grid">
              <label className="lx-field lx-field-wide"><span>Nombre completo</span><input autoComplete="name" value={nombreCompleto} onChange={(e) => setNombreCompleto(e.target.value)} placeholder="Ingresa tu nombre completo" /></label>
              <label className="lx-field"><span>Correo electrónico</span><input type="email" autoComplete="email" value={email} onChange={(e) => setEmail(e.target.value)} placeholder="Ingresa tu correo electrónico" /></label>
              <label className="lx-field"><span>Celular <small>Opcional</small></span><input type="tel" autoComplete="tel" value={telefono} onChange={(e) => setTelefono(e.target.value)} placeholder="Ingresa tu número de celular" /></label>
            </div>
            <fieldset className="lx-invoice-picker"><legend>Comprobante</legend><div className="lx-invoice-options">
              <button type="button" aria-pressed={tipoComprobante === 'BOLETA'} className={tipoComprobante === 'BOLETA' ? 'is-selected' : ''} onClick={() => { setTipoComprobante('BOLETA'); setNumeroDocumento(''); }}><span>Boleta</span><small>DNI</small></button>
              <button type="button" aria-pressed={tipoComprobante === 'FACTURA'} className={tipoComprobante === 'FACTURA' ? 'is-selected' : ''} onClick={() => { setTipoComprobante('FACTURA'); setNumeroDocumento(''); }}><span>Factura</span><small>RUC</small></button>
            </div></fieldset>
            <div className="lx-fields-grid lx-document-fields">
              <label className="lx-field"><span>{tipoComprobante === 'BOLETA' ? 'DNI' : 'RUC'}</span><input inputMode="numeric" value={numeroDocumento} onChange={handleDocumentoChange} placeholder={`Ingresa tu ${tipoComprobante === 'BOLETA' ? 'DNI' : 'RUC'}`} /></label>
              {tipoComprobante === 'FACTURA' && <label className="lx-field"><span>Razón social</span><input value={razonSocial} onChange={(e) => setRazonSocial(e.target.value)} placeholder="Ingresa la razón social" /></label>}
            </div>
          </section>
          <section className="lx-checkout-section lx-payment-section" aria-labelledby="checkout-payment-heading">
            <div className="lx-section-heading"><div><h3 id="checkout-payment-heading">Método de pago</h3><p>Elige cómo quieres completar tu matrícula.</p></div></div>
            <div className="lx-payment-options" role="group" aria-label="Métodos de pago">
              <button type="button" aria-pressed={paymentMethod === 'IZIPAY'} className={paymentMethod === 'IZIPAY' ? 'is-selected' : ''} onClick={() => setPaymentMethod('IZIPAY')}><CreditCard size={18} /><span>Tarjeta</span><small>Crédito o débito</small></button>
              <button type="button" aria-pressed={paymentMethod === 'YAPE_PLIN'} className={paymentMethod === 'YAPE_PLIN' ? 'is-selected' : ''} onClick={() => setPaymentMethod('YAPE_PLIN')}><Smartphone size={18} /><span>Yape / Plin</span><small>Pago móvil</small></button>
              <button type="button" aria-pressed={paymentMethod === 'TRANSFERENCIA'} className={paymentMethod === 'TRANSFERENCIA' ? 'is-selected' : ''} onClick={() => setPaymentMethod('TRANSFERENCIA')}><Building2 size={18} /><span>Transferencia</span><small>Banca móvil</small></button>
            </div>
            {paymentMethod === 'IZIPAY' && <div className="lx-method-panel" key="card"><div className="lx-method-intro"><div><h4>Pago seguro con tarjeta</h4><p>Ingresa los datos en la pasarela protegida.</p></div><span className="lx-secure-mark">256-bit SSL</span></div>
              <div className="lx-brand-row" aria-label="Tarjetas aceptadas"><img src={visaLogo} alt="Visa" /><img src={mastercardLogo} alt="Mastercard" /><img src={amexLogo} alt="American Express" /><img src={dinersLogo} alt="Diners Club" /></div>
              <button type="submit" className="lx-checkout-primary-action" disabled={isSubmitting}>{isSubmitting ? <><LoaderCircle size={17} className="lx-spinner" /> Conectando con izipay…</> : <>Continuar al pago <ArrowRight size={17} /><span>S/ {pricePen.toLocaleString('es-PE')}</span></>}</button>
            </div>}
            {paymentMethod === 'YAPE_PLIN' && <div className="lx-method-panel" key="wallet"><div className="lx-method-intro"><div><h4>Yape o Plin</h4><p>Transfiere desde tu billetera y envía la constancia.</p></div><img className="lx-yape-logo" src={yapeLogo} alt="Yape" /></div>
              <div className="lx-account-row"><div><small>Número de pago</small><strong>941 238 905</strong></div><button type="button" onClick={() => handleCopy('941238905', 'yape-num')} aria-label="Copiar número de pago">{copiedKey === 'yape-num' ? <Check size={16} /> : <Copy size={16} />}<span>{copiedKey === 'yape-num' ? 'Copiado' : 'Copiar'}</span></button></div>
              <p className="lx-payment-note">A nombre de Lysandri · Importe: <strong>S/ {pricePen.toLocaleString('es-PE')}</strong></p><button type="button" className="lx-checkout-whatsapp-action" onClick={() => handleWhatsAppConfirmation('Yape / Plin')}><MessageCircle size={17} /> Enviar constancia por WhatsApp <ArrowRight size={16} /></button>
            </div>}
            {paymentMethod === 'TRANSFERENCIA' && <div className="lx-method-panel lx-bank-panel" key="bank"><div className="lx-method-intro"><div><h4>Transferencia bancaria</h4><p>Selecciona una cuenta y comparte el comprobante.</p></div></div>
              <div className="lx-bank-list">
                <article className="lx-bank-card"><img src={bcpLogo} alt="Banco de Crédito del Perú" /><div className="lx-bank-details"><small>Cuenta corriente · Soles</small><strong>193-98218491-0-28</strong><small>CCI 0021930098218491028</small></div><button type="button" onClick={() => handleCopy('193-98218491-0-28', 'bcp-cta')} aria-label="Copiar cuenta BCP">{copiedKey === 'bcp-cta' ? <Check size={16} /> : <Copy size={16} />}</button></article>
                <article className="lx-bank-card"><img src={interbankLogo} alt="Interbank" /><div className="lx-bank-details"><small>Cuenta corriente · Soles</small><strong>200-3001849128</strong><small>CCI 00320000300184912831</small></div><button type="button" onClick={() => handleCopy('200-3001849128', 'ibk-cta')} aria-label="Copiar cuenta Interbank">{copiedKey === 'ibk-cta' ? <Check size={16} /> : <Copy size={16} />}</button></article>
              </div><p className="lx-payment-note">Importe a transferir: <strong>S/ {pricePen.toLocaleString('es-PE')}</strong></p><button type="button" className="lx-checkout-whatsapp-action" onClick={() => handleWhatsAppConfirmation('Transferencia bancaria')}><MessageCircle size={17} /> Enviar constancia por WhatsApp <ArrowRight size={16} /></button>
            </div>}
          </section>
          {errorMessage && <div className="lx-checkout-error" role="alert"><AlertCircle size={18} /><span>{errorMessage}</span></div>}
          <p className="lx-checkout-footnote">Al continuar, confirmas que los datos del comprobante son correctos.</p>
        </form>
<<<<<<< Updated upstream
=======
  const cuentasActivas = cuentasBancarias.filter((c) => c.activo && c.numeroCuenta);
=======
  const cuentasActivas = cuentasBancarias.filter((c) => c.activo && c.numeroCuenta && c.moneda?.toUpperCase() === priceCurrency);
>>>>>>> origin/feature/danny-desarrollo

  return (
    <div
      className="lx-checkout-shell"
      role="dialog"
      aria-modal="true"
      aria-labelledby="checkout-dialog-title"
    >
      {/* Backdrop */}
      <button
        type="button"
        className="lx-checkout-backdrop"
        onClick={onClose}
        aria-label="Cerrar modal"
      />

      {/* Modal Dialog */}
      <section className="lx-checkout-dialog">
        {/* Header con estilo editorial */}
        <header className="lx-checkout-header">
          <div className="lx-checkout-course">
            <p className="lx-checkout-kicker">
              <Sparkles size={12} style={{ display: 'inline', verticalAlign: '-1px', marginRight: '4px' }} />
              {verificacionLocal ? 'Verificación de compra · Prueba' : isPracticeOrder ? 'Inscripción de práctica' : compraHabilitada ? 'Inscripción al programa' : 'Información de inscripción'}
            </p>
            <h2 id="checkout-dialog-title">
              {selectedItems.length === 1
                ? activePlaybook.title
                : `Matrícula ejecutiva (${selectedItems.length} programas)`}
            </h2>
          </div>

          <div className="lx-checkout-price">
            <strong>{(activePlaybook.precioAprobado === true || verificacionLocal) && activePlaybook.price != null ? (priceCurrency === 'USD' ? `$${priceAmount}` : priceCurrency === 'PEN' ? `S/ ${priceAmount}` : 'Consultar precio') : 'Consultar precio'}</strong>
            <span>{verificacionLocal ? `${priceCurrency} · Importe referencial` : activePlaybook.precioAprobado === true ? priceCurrency : 'Consulta las condiciones de inscripción'}</span>
          </div>

          <button
            type="button"
            onClick={onClose}
            aria-label="Cerrar modal"
            className="lx-checkout-close"
          >
            <X size={18} />
          </button>
        </header>

        {/* Scrollable Body */}
        <div className="lx-checkout-body">
          

          {/* Desglose de seleccion multiple */}
          {selectedItems.length > 1 && (
            <div
              className="lx-checkout-itemized-summary"
              style={{
                background: 'rgba(255, 255, 255, 0.04)',
                border: '1px solid rgba(255, 255, 255, 0.08)',
                borderRadius: '8px',
                padding: '12px 14px',
                marginBottom: '14px',
              }}
            >
              <h4
                style={{
                  margin: '0 0 8px',
                  fontSize: '11px',
                  color: '#9eb0bc',
                  textTransform: 'uppercase',
                  letterSpacing: '0.06em',
                }}
              >
                Programas incluidos ({selectedItems.length})
              </h4>
              <ul style={{ listStyle: 'none', padding: 0, margin: 0 }}>
                {selectedItems.map((item, idx) => (
                  <li
                    key={item.id || item.programId}
                    style={{
                      display: 'flex',
                      justifyContent: 'space-between',
                      alignItems: 'center',
                      padding: '5px 0',
                      borderBottom: idx < selectedItems.length - 1 ? '1px solid rgba(255,255,255,0.06)' : 'none',
                      fontSize: '12px',
                    }}
                  >
                    <span style={{ color: '#e2e8f0', flex: 1, paddingRight: '8px' }}>
                      {item.title}
                    </span>
                    <strong style={{ color: '#53cbe5', fontFamily: 'monospace' }}>
                      {typeof item.price === 'number' && Number.isFinite(item.price) && item.currency && ['PEN', 'USD'].includes(item.currency.toUpperCase())
                        ? new Intl.NumberFormat('es-PE', { style: 'currency', currency: item.currency.toUpperCase() }).format(item.price)
                        : 'Precio no disponible'}
                    </strong>
                  </li>
                ))}
              </ul>
              <div
                style={{
                  display: 'flex',
                  justifyContent: 'space-between',
                  marginTop: '8px',
                  paddingTop: '8px',
                  borderTop: '1px solid rgba(255,255,255,0.12)',
                  fontSize: '12px',
                  fontWeight: 700,
                }}
              >
                <span style={{ color: '#ffffff' }}>{`Total combinado (${priceCurrency}):`}</span>
                <span style={{ color: '#ffffff', fontFamily: 'monospace' }}>
                  {priceCurrency && ['PEN', 'USD'].includes(priceCurrency)
                    ? new Intl.NumberFormat('es-PE', { style: 'currency', currency: priceCurrency }).format(priceAmount)
                    : 'Importe no disponible'}
                </span>
              </div>
            </div>
          )}

          {/* Tarjeta de Asesora Academica */}
          <div className="lx-advisor-box">
            <GraduationCap size={18} />
            <div style={{ flex: 1 }}>
              <strong>Atención de Lysandri Executive</strong>
              <p style={{ margin: '3px 0 0', fontSize: '11px', color: '#9eb0bc' }}>
                Consulta las condiciones de inscripción y los medios habilitados. El equipo revisará tu pago y el acceso académico que corresponda a tu programa.
              </p>
              <div style={{ display: 'flex', gap: '12px', marginTop: '6px', fontSize: '10px', color: '#8da2af', flexWrap: 'wrap' }}>
                <span style={{ display: 'inline-flex', alignItems: 'center', gap: '3px', color: '#34d399' }}>
                  <CheckCircle2 size={12} /> Orientación de inscripción
                </span>
                <span style={{ display: 'inline-flex', alignItems: 'center', gap: '3px', color: '#53cbe5' }}>
                  <GraduationCap size={12} /> Seguimiento de acceso
                </span>
                <span style={{ display: 'inline-flex', alignItems: 'center', gap: '3px', color: '#c084fc' }}>
                  <ShieldCheck size={12} /> Atención al cliente
                </span>
              </div>
            </div>
          </div>

          {/* Banner de Confirmación de Orden Registrada (cuando aplica) */}
          {!compraHabilitada && !isPracticeOrder && (
            <div className="lx-checkout-alert" role="alert">
              La inscripción de este programa todavía no puede confirmarse: {getUnpurchasableReason(programaNoDisponible)}.
              Podrás registrar tu compra cuando el programa esté habilitado.
            </div>
          )}
          {ordenRegistradaCodigo ? (
            <div className="lx-order-confirmed">
              <div style={{ display: 'flex', alignItems: 'flex-start', gap: '10px' }}>
                <CheckCircle2 size={22} style={{ color: '#34d399', flexShrink: 0, marginTop: '2px' }} />
                <div style={{ flex: 1 }}>
                  <h4>{ordenEsPractica ? 'Verificación de transferencia guardada' : '¡Orden Registrada en el Sistema Lysandri!'}</h4>
                  <p style={{ margin: '4px 0 8px', fontSize: '12px', fontFamily: 'monospace', color: '#6ee7b7' }}>
                    {ordenEsPractica ? 'Código de práctica:' : 'Código Oficial:'}{' '}
                    <strong style={{ fontSize: '16px', color: '#ffffff' }}>{ordenRegistradaCodigo}</strong>
                  </p>
                  <p style={{ margin: '0 0 10px', fontSize: '11px', lineHeight: 1.45, color: '#d1fae5' }}>
                    {ordenEsPractica ? (
                      <>Registro guardado en el entorno de práctica con estado <strong style={{ color: '#fbbf24', fontFamily: 'monospace' }}>PRACTICA</strong>. No se realizó ningún cobro ni se activaron accesos.</>
                    ) : (
                    <>Tu orden se encuentra en estado <strong style={{ color: '#fbbf24', fontFamily: 'monospace' }}>PENDIENTE_PAGO</strong>.
                        Por favor remite tu comprobante de abono bancario indicando este código.
                        Nuestro equipo revisará el abono y te confirmará el pago. Los accesos y el comprobante de venta se gestionan por separado.</>
                    )}
                  </p>
                  <div style={{ background: 'rgba(0,0,0,0.25)', border: '1px solid rgba(255,255,255,0.1)', borderRadius: '8px', padding: '10px', fontSize: '11px', marginBottom: '12px' }}>
                    <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '4px' }}>
                      <span style={{ color: '#9eb0bc' }}>{ordenEsPractica ? 'Total referencial:' : 'Importe Registrado:'}</span>
                      <strong style={{ color: '#ffffff', fontFamily: 'monospace' }}>{priceAmount} {priceCurrency}</strong>
                    </div>
                    {!ordenEsPractica && <>
                      <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '4px' }}>
                        <span style={{ color: '#9eb0bc' }}>Titular:</span>
                        <span style={{ color: '#ffffff' }}>{nombreCompleto}</span>
                      </div>
                      <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                        <span style={{ color: '#9eb0bc' }}>Comprobante:</span>
                        <span style={{ color: '#ffffff' }}>{tipoComprobante} ({numeroDocumento})</span>
                      </div>
                    </>}
                  </div>
                  <div style={{ display: 'flex', gap: '8px', flexWrap: 'wrap' }}>
                    {!ordenEsPractica && <VoucherWhatsApp key={ordenRegistradaCodigo} message={voucherMessage} />}
                    <button
                      type="button"
                      onClick={handleStartNewOrder}
                      className="lx-checkout-secondary-action"
                      style={{ marginTop: 0, flex: '0 0 auto', padding: '0 16px' }}
                    >
                      Iniciar Nueva Orden
                    </button>
                  </div>
                </div>
              </div>
            </div>
          ) : (compraHabilitada || isPracticeOrder) && (
            <>
              {errorMessage && (
                <div className="lx-checkout-error" role="alert">
                  <AlertCircle size={18} />
                  <div style={{ flex: 1 }}>
                    <span>{errorMessage}</span>
                    {(errorMessage.toLowerCase().includes('conflicto') ||
                      errorMessage.toLowerCase().includes('difieren') ||
                      errorMessage.toLowerCase().includes('clave')) && (
                      <div style={{ marginTop: '6px' }}>
                        <button
                          type="button"
                          onClick={handleStartNewOrder}
                          style={{ background: 'none', border: 'none', padding: 0, color: '#fcd34d', fontSize: '11px', textDecoration: 'underline', cursor: 'pointer', fontWeight: 'bold' }}
                        >
                          Iniciar una nueva compra con nueva clave
                        </button>
                      </div>
                    )}
                  </div>
                </div>
              )}

              {checkoutCliente ? (
                <CompraClientePrueba key={`${clienteId}:${selectionKey}`} clienteId={clienteId}
                  programas={selectedItems.map(item => item.programId)} />
              ) : <>
              {/* Sección 1: Datos del comprador */}
              <section className="lx-checkout-section" aria-labelledby="checkout-customer-heading">
                <div className="lx-section-heading">
                  <div>
                    <h3 id="checkout-customer-heading">{isPracticeOrder ? '1. Datos de contacto' : '1. Datos del Alumno y Facturación'}</h3>
                    <p>
                      {isPracticeOrder ? 'Se usarán para identificar el registro de práctica.' : 'Datos para identificar tu inscripción y coordinar su atención.'}
                    </p>
                  </div>
                </div>

                <div className="lx-fields-grid">
                  <div className="lx-field lx-field-wide">
                    <label htmlFor="checkout-name">
                      Nombres y apellidos completos <small>*</small>
                    </label>
                    <input
                      id="checkout-name"
                      type="text"
                      required
                      value={nombreCompleto}
                      onChange={(e) => setNombreCompleto(e.target.value)}
                      placeholder="Ej. Carlos Alberto Mendoza Alarcón"
                    />
                    <small>{isPracticeOrder ? 'Nombre de referencia para el registro.' : 'Escribe tu nombre completo tal como figura en tu documento.'}</small>
                  </div>

                  <div className="lx-field">
                    <label htmlFor="checkout-email">
                      Correo electrónico principal <small>*</small>
                    </label>
                    <input
                      id="checkout-email"
                      type="email"
                      required
                      value={email}
                      onChange={(e) => setEmail(e.target.value)}
                      placeholder="c.mendoza@empresa.com"
                    />
                    <small>{isPracticeOrder ? 'Correo asociado al registro.' : 'Para enviarte tus accesos al campus y comprobante de pago.'}</small>
                  </div>

                  <div className="lx-field">
                    <label htmlFor="checkout-phone">
                      Celular o WhatsApp <small>(Recomendado)</small>
                    </label>
                    <input
                      id="checkout-phone"
                      type="tel"
                      value={telefono}
                      onChange={(e) => setTelefono(e.target.value)}
                      placeholder="+51 984 567 123"
                    />
                    <small>Para acompañamiento académico y tutoría directa.</small>
                  </div>
                </div>

                {!isPracticeOrder && <>
                <fieldset className="lx-invoice-picker">
                  <legend>¿Tu comprobante es a título personal o para tu empresa? *</legend>
                  <div className="lx-invoice-options">
                    <button
                      type="button"
                      className={tipoComprobante === 'BOLETA' ? 'is-selected' : ''}
                      onClick={() => {
                        setTipoComprobante('BOLETA');
                        setNumeroDocumento('');
                      }}
                    >
                      <FileText size={16} />
                      <span>Personal (Boleta)</span>
                      <small>DNI 8 dígitos</small>
                    </button>
                    <button
                      type="button"
                      className={tipoComprobante === 'FACTURA' ? 'is-selected' : ''}
                      onClick={() => {
                        setTipoComprobante('FACTURA');
                        setNumeroDocumento('');
                      }}
                    >
                      <Building size={16} />
                      <span>Empresa (Factura)</span>
                      <small>RUC 11 dígitos deducible</small>
                    </button>
                  </div>
                </fieldset>

                <div className="lx-fields-grid lx-document-fields">
                  <div className={`lx-field ${tipoComprobante === 'BOLETA' ? 'lx-field-wide' : ''}`}>
                    <label htmlFor="checkout-doc">
                      {tipoComprobante === 'BOLETA' ? 'Número de DNI (8 dígitos) *' : 'Número de RUC (11 dígitos) *'}
                    </label>
                    <input
                      id="checkout-doc"
                      type="text"
                      required
                      inputMode="numeric"
                      value={numeroDocumento}
                      onChange={handleDocumentoChange}
                      placeholder={tipoComprobante === 'BOLETA' ? 'Ej. 45892147' : 'Ej. Por configurar'}
                    />
                  </div>

                  {tipoComprobante === 'FACTURA' && (
                    <div className="lx-field">
                      <label htmlFor="checkout-company">
                        Razón Social de la Empresa *
                      </label>
                      <input
                        id="checkout-company"
                        type="text"
                        required
                        value={razonSocial}
                        onChange={(e) => setRazonSocial(e.target.value)}
                        placeholder="Ej. Inversiones Tecnológicas del Perú S.A.C."
                      />
                    </div>
                  )}
                </div>
                </>}
              </section>

              {isPracticeOrder ? (
                <section className="lx-checkout-section" aria-labelledby="checkout-practice-heading">
                  <div className="lx-section-heading">
                    <div>
                      <h3 id="checkout-practice-heading">2. Registrar inscripción</h3>
                      <p>Se guardará una orden separada para revisar el recorrido con tu asesor.</p>
                    </div>
                  </div>
                  <div className="lx-method-panel">
                    <p style={{ margin: '0 0 14px', color: '#cbd5e1', fontSize: '12px', lineHeight: 1.5 }}>
                      Esta inscripción usa un programa referencial y un precio de muestra. Se registra en el backend como práctica; no procesa pagos, no genera comprobante y no da acceso a Moodle.
                    </p>
                    <button
                      type="button"
                      disabled={isSubmitting}
                      onClick={() => handleManualOrderRegistration('TRANSFERENCIA', 'Orden de práctica')}
                      className="lx-checkout-primary-action"
                    >
                      {isSubmitting ? (
                        <>
                          <LoaderCircle size={17} className="lx-spinner" />
                          <span>Guardando inscripción...</span>
                        </>
                      ) : (
                        <>
                          <GraduationCap size={16} />
                          <span>Registrar inscripción</span>
                          <ArrowRight size={16} />
                        </>
                      )}
                    </button>
                  </div>
                </section>
              ) : (
              <section className="lx-checkout-section" aria-labelledby="checkout-payment-heading">
                <div className="lx-section-heading">
                  <div>
                    <h3 id="checkout-payment-heading">
                      2. Elige tu método de pago preferido
                    </h3>
                    <p>
                      Selecciona cómo completar tu matrícula con respaldo oficial.
                    </p>
                  </div>
                </div>

                {errorMetodos && (
                  <p role="alert">No se pudo verificar la disponibilidad del pago con tarjeta.{' '}
                    <button type="button" onClick={() => setRevisionMetodos((valor) => valor + 1)}>Reintentar</button>
                  </p>
                )}
                <div className="lx-payment-options" role="group" aria-label="Métodos de pago">
                  <button
                    type="button"
                    aria-pressed={paymentMethod === 'IZIPAY'}
                    disabled={!izipayDisponible || verificacionLocal || selectedItems.some(item => item.pagoOnlineDisponible === false)}
                    className={paymentMethod === 'IZIPAY' ? 'is-selected' : ''}
                    onClick={() => setPaymentMethod('IZIPAY')}
                  >
                    <CreditCard size={18} />
                    <span>Tarjeta Online</span>
                    <small>{izipayDisponible ? 'izipay Online' : errorMetodos ? 'No disponible' : 'Próximamente'}</small>
                  </button>

                  <button
                    type="button"
                    aria-pressed={paymentMethod === 'YAPE_PLIN'}
                    className={paymentMethod === 'YAPE_PLIN' ? 'is-selected' : ''}
                    disabled={verificacionLocal}
                    onClick={() => setPaymentMethod('YAPE_PLIN')}
                  >
                    <Smartphone size={18} />
                    <span>Yape / Plin</span>
                    <small>Pago móvil</small>
                  </button>

                  <button
                    type="button"
                    aria-pressed={paymentMethod === 'TRANSFERENCIA'}
                    className={paymentMethod === 'TRANSFERENCIA' ? 'is-selected' : ''}
                    onClick={() => setPaymentMethod('TRANSFERENCIA')}
                  >
                    <Building2 size={18} />
                    <span>Transferencia Bancaria</span>
                    <small>BCP e Interbank</small>
                  </button>
                </div>

                {/* Panel IZIPAY */}
                {paymentMethod === 'IZIPAY' && (
                  <div className="lx-method-panel" key="card">
                    {izipayData ? (
                      <div>
                        <div className="lx-method-intro">
                          <div>
                            <h4>Pasarela Oficial izipay Online</h4>
                            <p>Ingresa los datos de tu tarjeta en el formulario seguro.</p>
                          </div>
                          <span className="lx-secure-mark">Conexión Cifrada SSL 3D Secure</span>
                        </div>

                        <div style={{ marginTop: '12px', display: 'grid', gap: '6px', fontSize: '11px' }}>
                          <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                            <span style={{ color: '#9eb0bc' }}>Código de Orden:</span>
                            <strong style={{ color: '#53cbe5', fontFamily: 'monospace' }}>{izipayData.codigoOrden}</strong>
                          </div>
                          <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                            <span style={{ color: '#9eb0bc' }}>Total a Pagar:</span>
                            <strong style={{ color: '#ffffff' }}>{priceCurrency === 'PEN' ? 'S/' : '$'} {priceAmount} {priceCurrency}</strong>
                          </div>
                        </div>

                        {izipaySdkError && (
                          <div className="lx-checkout-error" style={{ marginTop: '12px' }}>
                            <AlertCircle size={18} />
                            <div style={{ flex: 1 }}>
                              <p style={{ margin: 0 }}>{izipaySdkError}</p>
                              <button
                                type="button"
                                onClick={initKryptonSdk}
                                className="lx-checkout-secondary-action"
                                style={{ marginTop: '8px', minHeight: '32px', fontSize: '11px', width: 'auto', padding: '0 12px' }}
                              >
                                Reintentar carga de pasarela
                              </button>
                            </div>
                          </div>
                        )}

                        {izipayVerifying ? (
                          <div style={{ textAlign: 'center', padding: '24px 12px' }}>
                            <LoaderCircle size={32} className="lx-spinner" style={{ margin: '0 auto 8px', color: '#53cbe5' }} />
                            <h4 style={{ color: '#ffffff', fontSize: '14px' }}>Verificando transacción de forma segura...</h4>
                            <p style={{ color: '#9eb0bc', fontSize: '11px', margin: '4px 0 0' }}>Por favor espere mientras confirmamos la operación con el servidor.</p>
                          </div>
                        ) : (
                          <div style={{ margin: '14px 0', padding: '14px', background: '#0b1622', border: '1px dashed #304858', borderRadius: '8px', textAlign: 'center' }}>
                            <div className="kr-embedded" kr-form-token={izipayData.formToken}>
                              {izipaySdkLoading && (
                                <div style={{ padding: '20px 0' }}>
                                  <LoaderCircle size={28} className="lx-spinner" style={{ margin: '0 auto 8px', color: '#53cbe5' }} />
                                  <p style={{ fontSize: '12px', color: '#d1e2ec' }}>Cargando pasarela segura izipay Online...</p>
                                </div>
                              )}
                              {izipayFormReady && !izipaySdkError && !izipaySdkLoading && (
                                <div style={{ padding: '8px 0', color: '#d1e2ec' }}>
                                  <p style={{ fontSize: '12px', fontWeight: 'bold' }}>Formulario inteligente de pago preparado</p>
                                  <p style={{ fontSize: '10px', color: '#8da2af', maxWidth: '380px', margin: '4px auto 0' }}>
                                    Token seguro emitido por el servidor. La transacción se valida directamente con la pasarela mediante notificación segura IPN.
                                  </p>
                                </div>
                              )}
                              <div className="kr-pan my-2"></div>
                              <div className="kr-expiry my-2"></div>
                              <div className="kr-security-code my-2"></div>
                              {izipayFormReady && !izipaySdkError && !izipaySdkLoading && (
                                <button className="kr-payment-button w-full mt-3">
                                  Pagar {priceCurrency === 'PEN' ? 'S/' : '$'} {priceAmount} {priceCurrency}
                                </button>
                              )}
                              <div className="kr-form-error text-xs text-rose-400 mt-2"></div>
                            </div>
                          </div>
                        )}

                        <p style={{ fontSize: '11px', color: '#8da2af', margin: '10px 0' }}>
                          Al completar el pago en el formulario seguro, el backend registrará el cobro y procesará la matrícula en el Campus Virtual.
                        </p>

                        <button
                          type="button"
                          onClick={handleStartNewOrder}
                          className="lx-checkout-secondary-action"
                        >
                          Volver a opciones de pago
                        </button>
                      </div>
                    ) : (
                      <div>
                        <div className="lx-method-intro">
                          <div>
                            <h4>Pago seguro con tarjeta</h4>
                            <p>Ingresa los datos en la pasarela protegida de izipay Online.</p>
                          </div>
                          <span className="lx-secure-mark">256-bit SSL · 3D Secure</span>
                        </div>

                        <div className="lx-brand-row" aria-label="Tarjetas aceptadas">
                          <img src={visaLogo} alt="Visa" />
                          <img src={mastercardLogo} alt="Mastercard" />
                          <img src={amexLogo} alt="American Express" />
                          <img src={dinersLogo} alt="Diners Club" />
                        </div>

                        <p className="lx-payment-note" style={{ marginBottom: '14px' }}>
                          Tu pago se procesa de forma segura con liquidación bancaria y validación 3D Secure, aprovisionando tus accesos una vez recibida la confirmación IPN de la pasarela.
                        </p>

                        <button
                          type="button"
                          onClick={handleSubmitIzipay}
                          disabled={isSubmitting || !compraHabilitada}
                          className="lx-checkout-primary-action"
                        >
                          {isSubmitting ? (
                            <>
                              <LoaderCircle size={17} className="lx-spinner" />
                              <span>Conectando con izipay Online...</span>
                            </>
                          ) : (
                            <>
                              <Lock size={16} />
                              <span>Pagar con izipay Online • {priceCurrency === 'PEN' ? 'S/' : '$'} {priceAmount} {priceCurrency}</span>
                              <ArrowRight size={16} />
                            </>
                          )}
                        </button>
                      </div>
                    )}
                  </div>
                )}

                {/* Panel YAPE_PLIN */}
                {paymentMethod === 'YAPE_PLIN' && (
                  <div className="lx-method-panel" key="wallet">
                    <div className="lx-method-intro">
                      <div>
                        <h4>Yape o Plin</h4>
                        <p>Transfiere desde tu billetera móvil y registra tu comprobante.</p>
                      </div>
                      <img className="lx-yape-logo" src={yapeLogo} alt="Yape" />
                    </div>

                    <p>Consulta con Administración para confirmar el número de pago autorizado y la moneda antes de realizar un abono.</p>
                    <a href="https://wa.me/51954111044" target="_blank" rel="noopener noreferrer" className="lx-checkout-primary-action">Consultar medios de pago</a>
                  </div>
                )}

                {/* Panel TRANSFERENCIA */}
                {paymentMethod === 'TRANSFERENCIA' && (
                  <div className="lx-method-panel lx-bank-panel" key="bank">
                    <div className="lx-method-intro">
                      <div>
                        <h4>Transferencia Bancaria Oficial</h4>
                        <p>Usa únicamente los datos y la moneda de una cuenta habilitada.</p>
                      </div>
                      <span className="lx-secure-mark font-mono">
                        {priceCurrency === 'PEN' ? 'S/' : '$'} {priceAmount} {priceCurrency}
                      </span>
                    </div>

                    {cargandoCuentas ? (
                      <div style={{ textAlign: 'center', padding: '20px 0', fontSize: '11px', color: '#9eb0bc' }}>
                        <LoaderCircle size={20} className="lx-spinner" style={{ margin: '0 auto 6px', color: '#53cbe5' }} />
                        <span>Consultando cuentas bancarias oficiales autorizadas...</span>
                      </div>
                    ) : cuentasActivas.length > 0 ? (
                      <div className="lx-bank-list">
                        {cuentasActivas.map((cta) => {
                          const isBcp = (cta.banco || '').toUpperCase().includes('BCP');
                          const isIbk = (cta.banco || '').toUpperCase().includes('INTERBANK');
                          const logo = isBcp ? bcpLogo : isIbk ? interbankLogo : null;
                          return (
                            <article className="lx-bank-card" key={cta.id}>
                              {logo ? (
                                <img src={logo} alt={cta.banco} />
                              ) : (
                                <div style={{ width: '60px', height: '32px', display: 'grid', placeItems: 'center', background: '#1a2f42', borderRadius: '4px' }}>
                                  <Building2 size={18} style={{ color: '#53cbe5' }} />
                                </div>
                              )}
                              <div className="lx-bank-details">
                                <strong className="font-bold text-xs">{cta.banco}</strong>
                                <small>{cta.moneda === 'USD' ? 'Dólares americanos (USD)' : cta.moneda === 'PEN' ? 'Soles (PEN)' : cta.moneda}</small>
                                <small>Titular: {cta.titular}</small>
                                {cta.numeroCuenta && (
                                  <div style={{ display: 'flex', alignItems: 'center', gap: '6px', marginTop: '2px' }}>
                                    <strong style={{ fontSize: '11px', color: '#f1f6f8' }}>{cta.numeroCuenta}</strong>
                                    <button
                                      type="button"
                                      onClick={() => handleCopy(cta.numeroCuenta!, `${cta.id}-num`)}
                                      aria-label={`Copiar cuenta ${cta.banco}`}
                                    >
                                      {copiedKey === `${cta.id}-num` ? <Check size={12} /> : <Copy size={12} />}
                                    </button>
                                  </div>
                                )}
                                {cta.cci && (
                                  <div style={{ display: 'flex', alignItems: 'center', gap: '6px', fontSize: '9px', color: '#8da2af' }}>
                                    <span>CCI {cta.cci}</span>
                                    <button
                                      type="button"
                                      onClick={() => handleCopy(cta.cci!, `${cta.id}-cci`)}
                                      aria-label={`Copiar CCI ${cta.banco}`}
                                    >
                                      {copiedKey === `${cta.id}-cci` ? <Check size={12} /> : <Copy size={12} />}
                                    </button>
                                  </div>
                                )}
                              </div>
                            </article>
                          );
                        })}
                      </div>
                    ) : (
                      <div style={{ padding: '12px', background: 'rgba(245,158,11,0.1)', border: '1px solid rgba(245,158,11,0.3)', borderRadius: '8px', color: '#fef3c7', fontSize: '11px', marginTop: '12px' }}>
                        <strong>Cuentas Corrientes en Configuración Oficial</strong>
                        <p style={{ margin: '4px 0 0', lineHeight: 1.4 }}>
                          No hay cuentas bancarias disponibles para la moneda de esta compra. Contacta con admisiones antes de realizar un abono.
                        </p>
                      </div>
                    )}

                    <p className="lx-payment-note">
                      Importe a transferir: <strong>{priceCurrency === 'PEN' ? 'S/' : '$'} {priceAmount} {priceCurrency}</strong>
                    </p>

                    <p style={{ fontSize: '11px', color: '#8da2af', margin: '10px 0 14px' }}>
                      Registraremos tu solicitud pendiente de pago. El equipo autorizado revisará tu abono antes de confirmar la compra y gestionar tus accesos.
                    </p>

                    <button
                      type="button"
                      disabled={isSubmitting || !compraHabilitada || cargandoCuentas || cuentasActivas.length === 0}
                      onClick={() => handleManualOrderRegistration('TRANSFERENCIA', 'Transferencia Bancaria')}
                      className="lx-checkout-primary-action"
                    >
                      {isSubmitting ? (
                        <>
                          <LoaderCircle size={17} className="lx-spinner" />
                          <span>Registrando orden en el servidor...</span>
                        </>
                      ) : (
                        <>
                          <Building2 size={16} />
                          <span>Registrar Orden y Coordinar Transferencia</span>
                          <ArrowRight size={16} />
                        </>
                      )}
                    </button>
                  </div>
                )}
              </section>
              )}
              </>}
            </>
          )}

          {/* Footer con asistencia directa y nota */}
          <div style={{ marginTop: '16px', display: 'flex', alignItems: 'center', justifyContent: 'space-between', padding: '12px 14px', background: '#0e1a26', border: '1px solid #253a4a', borderRadius: '8px', fontSize: '11px', flexWrap: 'wrap', gap: '8px' }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
              <HeartHandshake size={18} style={{ color: '#34d399' }} />
              <div>
                <strong style={{ color: '#ffffff' }}>¿Deseas atención personalizada o pago corporativo?</strong>
                <p style={{ margin: 0, color: '#8da2af', fontSize: '10px' }}>El equipo de Lysandri te orienta sobre inscripción y medios de pago.</p>
              </div>
            </div>
            <a
              href="https://wa.me/51954111044?text=Hola%20Lysandri,%20deseo%20asistencia%20con%20mi%20matr%C3%ADcula%20y%20m%C3%A9todos%20de%20pago"
              target="_blank"
              rel="noopener noreferrer"
              style={{ display: 'inline-flex', alignItems: 'center', gap: '6px', padding: '6px 12px', background: '#123d36', border: '1px solid #287c68', borderRadius: '6px', color: '#e7fff6', fontSize: '10px', fontWeight: 'bold', textDecoration: 'none' }}
            >
              <MessageCircle size={14} />
              <span>Chatear por WhatsApp</span>
            </a>
          </div>

          {(compraHabilitada || isPracticeOrder) && <p className="lx-checkout-footnote">
            {isPracticeOrder ? 'Esta inscripción se guardará en el entorno de práctica y no procesará ningún pago.' : 'Al continuar, confirmas que los datos del comprobante son correctos.'}
          </p>}
        </div>
>>>>>>> origin/feature/danny-desarrollo
=======
>>>>>>> Stashed changes
      </section>
    </div>
  );
};
