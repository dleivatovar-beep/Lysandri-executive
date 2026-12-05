import React, { useMemo, useState } from 'react';
import {
  ArrowLeft,
  ArrowRight,
  ArrowUpRight,

  BookOpen,
  Bot,
  Building2,
  CheckCircle2,
  ChevronDown,
  GraduationCap,
  LoaderCircle,
  MessageCircle,
  Phone,
  RefreshCw,
  ShieldAlert,
  ShieldCheck,

} from 'lucide-react';
import architectureImage from '../assets/hero-arquitectura-editorial.png';
import { ProgramRow } from '../components/marketplace/ProgramRow';
import { SearchBar } from '../components/marketplace/SearchBar';
import { CartDrawer } from '../components/marketplace/CartDrawer';
import { EditorialSyllabusModal } from '../components/marketplace/EditorialSyllabusModal';
import { ExecutiveChatDrawer } from '../components/chat/ExecutiveChatDrawer';
import { CorporateInCompanyModal } from '../components/marketplace/CorporateInCompanyModal';
import { CheckoutModal } from '../components/marketplace/CheckoutModal';
import { Category, Playbook } from '../types';
import { useCart, isPlaybookPurchasable } from '../context/CartContext';
import './marketplace-editorial.css';

interface MarketplaceViewProps {
  playbooks: Playbook[];
  categories: Category[];
  isLoading?: boolean;
  errorMessage?: string;
  selectingId?: string | null;
  onRetry?: () => void;
  onSelectPlaybook?: (playbook: Playbook) => void | Promise<void>;
}

const TIERS = [
  { id: 'ALL', label: 'Todos' },
  { id: 'ENTERPRISE', label: 'Enterprise' },
  { id: 'ADVANCED', label: 'Advanced' },
  { id: 'ESSENTIAL', label: 'Essential' },
] as const;

const FAQ_ITEMS = [
 {question:'Cómo consulto una inscripción?',answer:'Revisa el programa y su sílabo. Usa Solicitar información o comunícate con Atención de Lysandri para confirmar las condiciones de inscripción.'},
 {question:'Cómo consulto los medios de pago?',answer:'Los medios habilitados aparecen al registrar una compra. Si necesitas confirmar un destino bancario o un importe, consulta con Administración antes de transferir.'},
 {question:'Dónde reviso mi acceso al aula?',answer:'Inicia sesión y consulta Mis cursos. La matrícula depende de la confirmación del pago y del acceso académico correspondiente.'},
 {question:'Cómo solicito un comprobante o certificado?',answer:'Registra una solicitud desde Atención al cliente indicando el curso y el código de compra. El equipo revisará la documentación que corresponda.'},
 {question:'Cómo solicito capacitación para mi empresa?',answer:'Completa el formulario de información para empresas o escribe al WhatsApp +51 954 111 044.'},
];

export const MarketplaceView: React.FC<MarketplaceViewProps> = ({
  playbooks,
  isLoading = false,
  errorMessage = '',
  onRetry,
  onSelectPlaybook,
}) => {
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedTier, setSelectedTier] = useState<string>('ALL');
  const [featuredIndex, setFeaturedIndex] = useState(0);
  const [featuredDirection, setFeaturedDirection] = useState<'next' | 'previous'>('next');
  const [isAiOpen, setIsAiOpen] = useState(false);
  const [isCorporateOpen, setIsCorporateOpen] = useState(false);
  const [selectedForSyllabus, setSelectedForSyllabus] = useState<Playbook | null>(null);
  const [selectedForAi, setSelectedForAi] = useState<Playbook | null>(null);
<<<<<<< HEAD
  const [selectedForCheckout, setSelectedForCheckout] = useState<Playbook | null>(null);
<<<<<<< HEAD
=======
=======
  const [selectedForCheckout, setSelectedForCheckout] = useState<Playbook[]>([]);
>>>>>>> origin/feature/danny-desarrollo
  const [openFaqIndex, setOpenFaqIndex] = useState<number | null>(null);
>>>>>>> origin/feature/danny-desarrollo

  const {
    cartItems,
    addToCart,
    removeFromCart,
    clearCart,
    isCartOpen,
    setIsCartOpen,
    verificationStatus,
    verificationError,
    retryVerification,
  } = useCart();
  const featured = playbooks.length > 0 ? playbooks[featuredIndex % playbooks.length] : null;

  const filteredPlaybooks = useMemo(() => {
    const query = searchQuery.trim().toLowerCase();
    return playbooks.filter((playbook) => {
      const matchesTier = selectedTier === 'ALL' || playbook.tier === selectedTier;
      const matchesSearch =
        !query ||
        playbook.title.toLowerCase().includes(query) ||
        playbook.description.toLowerCase().includes(query) ||
        playbook.tags.some((tag) => tag.toLowerCase().includes(query)) ||
        Boolean(playbook.instructor?.toLowerCase().includes(query));
      return matchesTier && matchesSearch;
    });
  }, [playbooks, searchQuery, selectedTier]);

  const askAi = (playbook: Playbook) => {
    setSelectedForAi(playbook);
    setIsAiOpen(true);
  };

  const handleEnroll = (playbook: Playbook) => {
<<<<<<< HEAD
    if (onSelectPlaybook) void onSelectPlaybook(playbook);
    setSelectedForCheckout(playbook);
  };

  const scrollToCatalog = () => document.getElementById('catalogo-section')?.scrollIntoView({ behavior: 'smooth' });
=======
    if (onSelectPlaybook) {
      void onSelectPlaybook(playbook);
    }
    setSelectedForCheckout([playbook]);
  };

  const scrollToCatalog = () =>
    document.getElementById('catalogo-section')?.scrollIntoView({ behavior: 'smooth' });

>>>>>>> origin/feature/danny-desarrollo
  const shiftFeatured = (step: number) => {
    if (playbooks.length < 2) return;
    setFeaturedDirection(step > 0 ? 'next' : 'previous');
    setFeaturedIndex((current) => (current + step + playbooks.length) % playbooks.length);
  };

  return (
    <div className="lx-marketplace">
      

      {/* 1. HERO EDITORIAL DE JARED */}
      <section className="lx-hero" aria-labelledby="lx-hero-title">
        <div className="lx-hero-visual" aria-hidden="true">
          <img src={architectureImage} alt="" />
        </div>
        <div className="lx-hero-copy">
<<<<<<< HEAD
          <h1 id="lx-hero-title">Programas para <span>avanzar con propósito</span></h1>
          <p>Explora la oferta académica, compara contenidos y encuentra el programa que mejor se adapta a tus objetivos profesionales.</p>
=======
          <h1 id="lx-hero-title">
            Programas para <span>avanzar con propósito.</span>
          </h1>
          <p>
            Explora la oferta académica, compara contenidos y encuentra el programa que mejor se adapta a tus
            objetivos profesionales.
          </p>
>>>>>>> origin/feature/danny-desarrollo
          <button type="button" className="lx-hero-cta" onClick={scrollToCatalog}>
            Explorar programas <ArrowRight aria-hidden="true" />
          </button>
          <div className="lx-hero-signature">Tecnología aplicada. Liderazgo ejecutivo.</div>
        </div>

        <aside className="lx-feature" aria-label="Programa destacado">
          {featured ? (
            <>
              <div className="lx-feature-top">
                <span className="lx-feature-counter">Programa destacado</span>
                <div className="lx-feature-nav">
                  <button
                    type="button"
                    onClick={() => shiftFeatured(-1)}
                    disabled={playbooks.length < 2}
                    aria-label="Programa anterior"
                  >
                    <ArrowLeft aria-hidden="true" />
                  </button>
                  <button
                    type="button"
                    onClick={() => shiftFeatured(1)}
                    disabled={playbooks.length < 2}
                    aria-label="Programa siguiente"
                  >
                    <ArrowRight aria-hidden="true" />
                  </button>
                </div>
              </div>
              <div
                className="lx-feature-progress"
                role="progressbar"
                aria-label="Posición en programas destacados"
                aria-valuemin={1}
                aria-valuemax={playbooks.length}
                aria-valuenow={(featuredIndex % playbooks.length) + 1}
              >
                <span
                  style={{
                    transform: `scaleX(${((featuredIndex % playbooks.length) + 1) / playbooks.length})`,
                  }}
                />
              </div>
              <div
                key={featured.id}
                className={`lx-feature-slide lx-feature-slide-${featuredDirection}`}
                aria-live="polite"
                aria-atomic="true"
              >
                <div className="lx-feature-content">
                  <span className="lx-feature-category">
                    {featured.category}
                    
                  </span>
                  <h2>{featured.title}</h2>
                  <p>{featured.description}</p>
                  {featured.duration && <span className="lx-feature-duration">{featured.duration}</span>}
                </div>
                <button
                  type="button"
                  className="lx-feature-cta"
                  onClick={() => setSelectedForSyllabus(featured)}
                >
                  Ver sílabo <ArrowUpRight aria-hidden="true" />
                </button>
              </div>
            </>
          ) : (
            <div className="lx-feature-empty">Los programas aparecerán aquí cuando estén disponibles.</div>
          )}
        </aside>
      </section>

      {/* 2. CONCIERGE EJECUTIVO HUMANO (LIC. SOFÍA VALDIVIA) */}
      <section className="lx-concierge-strip" aria-label="Atención personalizada de admisiones">
        <div className="lx-concierge-info">
          <div className="lx-concierge-avatar"><MessageCircle aria-hidden="true" /></div>
          <div className="lx-concierge-text">
            <h4>
              Atención de Lysandri Executive
            </h4>
            <p>
              Consulta sobre programas, inscripciones y atención para tu empresa.
            </p>
          </div>
        </div>
        <div className="lx-concierge-actions">
          <a
            href="https://wa.me/51954111044?text=Hola%20Lysandri%2C%20quisiera%20asesor%C3%ADa%20personalizada%20sobre%20los%20programas%20ejecutivos%20de%20Lysandri."
            target="_blank"
            rel="noopener noreferrer"
            className="lx-concierge-btn-wa"
          >
            <MessageCircle aria-hidden="true" style={{ width: '1.05rem', height: '1.05rem' }} />
            <span>Chat WhatsApp</span>
          </a>
          <a href="tel:+51954111044" className="lx-concierge-btn-phone">
            <Phone aria-hidden="true" style={{ width: '0.95rem', height: '0.95rem' }} />
            <span>+51 954 111 044</span>
          </a>
        </div>
      </section>

      {/* 3. CATÁLOGO EDITORIAL DE JARED CON ENROLLMENT DIRECTO */}
      <section id="catalogo-section" className="lx-catalog" aria-labelledby="lx-catalog-title">
        <div className="lx-catalog-heading">
          <div>
            <h2 id="lx-catalog-title">Explora los programas</h2>
            <p>Encuentra un programa por nombre o nivel y revisa su sílabo antes de decidir.</p>
          </div>
<<<<<<< HEAD
          <SearchBar searchQuery={searchQuery} setSearchQuery={setSearchQuery} />
        </div>
        <div className="lx-catalog-filters">
=======
          <SearchBar
            searchQuery={searchQuery}
            setSearchQuery={setSearchQuery}
            resultsCount={filteredPlaybooks.length}
          />
        </div>
        <div className="lx-catalog-filters">
          <CategoryFilter
            categories={categories}
            selectedCategory={selectedCategory}
            onSelectCategory={setSelectedCategory}
          />
>>>>>>> origin/feature/danny-desarrollo
          <div className="lx-tier-filter" aria-label="Filtrar por nivel">
            {TIERS.map((tier) => (
              <button
                key={tier.id}
                type="button"
                aria-pressed={selectedTier === tier.id}
                onClick={() => setSelectedTier(tier.id)}
              >
                {tier.label}
              </button>
            ))}
          </div>
        </div>

        {isLoading ? (
          <div className="lx-catalog-state" role="status">
            <LoaderCircle className="animate-spin" aria-hidden="true" /> Cargando programas...
          </div>
        ) : errorMessage && playbooks.length === 0 ? (
          <div className="lx-catalog-state lx-catalog-error" role="alert">
            <ShieldAlert aria-hidden="true" />
            <div>
              <strong>No se pudo cargar el catálogo</strong>
              <p>{errorMessage}</p>
            </div>
            <div className="flex flex-wrap gap-2 pt-2">
              {onRetry && (
                <button type="button" onClick={onRetry}>
                  <RefreshCw aria-hidden="true" /> Reintentar
                </button>
              )}
            </div>
          </div>
        ) : playbooks.length === 0 ? (
          <div className="lx-catalog-state">
            <BookOpen aria-hidden="true" />
            <div>
              <strong>No hay programas disponibles</strong>
              <p>Actualmente no hay programas académicos publicados en la plataforma.</p>
            </div>
          </div>
        ) : filteredPlaybooks.length === 0 ? (
          <div className="lx-catalog-state">
            <BookOpen aria-hidden="true" />
<<<<<<< HEAD
            <div><strong>No hay programas con esos filtros</strong><p>Prueba otra búsqueda o vuelve a ver toda la oferta.</p></div>
            <button type="button" onClick={() => { setSearchQuery(''); setSelectedTier('ALL'); }}>Restablecer filtros</button>
=======
            <div>
              <strong>No hay programas con esos filtros</strong>
              <p>Prueba otra búsqueda o vuelve a ver toda la oferta.</p>
            </div>
            <button
              type="button"
              onClick={() => {
                setSearchQuery('');
                setSelectedCategory('ALL');
                setSelectedTier('ALL');
              }}
            >
              Restablecer filtros
            </button>
>>>>>>> origin/feature/danny-desarrollo
          </div>
        ) : (
          <div className="lx-program-list">
            {filteredPlaybooks.map((playbook) => (
<<<<<<< HEAD
              <ProgramRow key={playbook.id} playbook={playbook} onPreviewSyllabus={setSelectedForSyllabus} onAddToCart={addToCart} onAskAi={askAi} onEnroll={handleEnroll} />
=======
              <ProgramRow
                key={playbook.id}
                playbook={playbook}
                onPreviewSyllabus={setSelectedForSyllabus}
                onAddToCart={addToCart}
                onAskAi={askAi}
                onEnroll={handleEnroll}
              />
>>>>>>> origin/feature/danny-desarrollo
            ))}
          </div>
        )}
      </section>

      {/* 4. METODOLOGÍA EDITORIAL DE JARED */}
      <section id="metodologia-section" className="lx-method" aria-labelledby="lx-method-title">
        <div className="lx-method-heading">
          <h2 id="lx-method-title">Formación pensada para aplicar</h2>
          <p>Una experiencia que conecta contenido, acompañamiento y verificación de lo aprendido.</p>
        </div>
        <div className="lx-method-grid">
          <article>
            <GraduationCap aria-hidden="true" />
            <h3>Acceso académico</h3>
            <p>
              Consulta tus cursos y solicita asistencia para ingresar al aula y revisar tus materiales.
            </p>
            <span>
              <CheckCircle2 aria-hidden="true" /> Seguimiento de tu matrícula
            </span>
          </article>
          <article>
            <Bot aria-hidden="true" />
            <h3>Tutor RAG semántico</h3>
            <p>
              Recuperación semántica basada en los materiales de la plataforma para consultar dudas con referencias
              a los documentos consultados.
            </p>
            <span>
              <CheckCircle2 aria-hidden="true" /> Consulta sobre el contenido
            </span>
          </article>
          <article>
            <ShieldCheck aria-hidden="true" />
            <h3>Atención al cliente</h3>
            <p>
              Registra consultas sobre pagos, accesos y certificados y revisa la respuesta del equipo.
            </p>
            <span>
              <CheckCircle2 aria-hidden="true" /> Solicitudes con seguimiento
            </span>
          </article>
        </div>
      </section>

      {/* 7. GARANTÍA DE SATISFACCIÓN Y PREGUNTAS FRECUENTES */}
      <section className="lx-guarantee-section" aria-label="Preguntas frecuentes">
        <div className="lx-faq-container">
          <div style={{ marginBottom: '2rem', textAlign: 'center' }}>
            <h2
              style={{
                fontFamily: "'Barlow Condensed', Bahnschrift, 'Arial Narrow', sans-serif",
                fontSize: '2.5rem',
                fontWeight: 700,
              }}
            >
              Preguntas Frecuentes
            </h2>
            <p style={{ color: 'var(--lx-muted)', fontSize: '0.9rem', marginTop: '0.3rem' }}>
              Orientación sobre inscripción, pagos y acceso a tus programas.
            </p>
          </div>

          <div className="lx-faq-list">
            {FAQ_ITEMS.map((item, index) => {
              const isOpen = openFaqIndex === index;
              return (
                <div key={index} className="lx-faq-item">
                  <button
                    type="button"
                    className="lx-faq-trigger"
                    aria-expanded={isOpen}
                    onClick={() => setOpenFaqIndex(isOpen ? null : index)}
                  >
                    <span>{item.question}</span>
                    <ChevronDown aria-hidden="true" />
                  </button>
                  {isOpen && <div className="lx-faq-content">{item.answer}</div>}
                </div>
              );
            })}
          </div>
        </div>
      </section>

      {/* 8. IN-COMPANY CORPORATE DE JARED */}
      <section id="in-company-section" className="lx-corporate" aria-labelledby="lx-corporate-title">
        <div>
<<<<<<< HEAD
          <h2 id="lx-corporate-title">Capacitación para equipos de tecnología</h2>
          <p>Diseñamos mallas a medida para organizaciones, con cohortes cerradas, seguimiento del progreso y consultoría aplicada.</p>
=======
          <h2 id="lx-corporate-title">Capacitación para equipos de tecnología.</h2>
          <p>
            Diseñamos mallas a medida para organizaciones, con cohortes cerradas, seguimiento del progreso y
            consultoría aplicada.
          </p>
>>>>>>> origin/feature/danny-desarrollo
          <div className="lx-corporate-points">
            <span>Atención para empresas</span>
            <span>Cohortes cerradas</span>
            <span>Seguimiento del aprendizaje</span>
          </div>
        </div>
        <button type="button" onClick={() => setIsCorporateOpen(true)}>
          <Building2 aria-hidden="true" /> Solicitar información <ArrowUpRight aria-hidden="true" />
        </button>
      </section>

      {/* BOTÓN FLOTANTE WHATSAPP CONCIERGE */}
      <a
        href="https://wa.me/51954111044?text=Hola%20Lysandri%2C%20quisiera%20consultar%20sobre%20la%20matr%C3%ADcula%20y%20programas%20de%20Lysandri."
        target="_blank"
        rel="noopener noreferrer"
        className="lx-whatsapp-floating"
        aria-label="Atención de Lysandri por WhatsApp"
      >
        <MessageCircle aria-hidden="true" />
        <span>Atención por WhatsApp</span>
      </a>

      {/* BOTÓN FLOTANTE ASISTENTE IA DE JARED */}
      <button
        type="button"
        className="lx-chat-launcher"
        onClick={() => setIsAiOpen(true)}
        aria-label="Abrir asistente de cursos y atención al cliente"
      >
        <Bot aria-hidden="true" />
        <span>Consulta al asistente</span>
      </button>

<<<<<<< HEAD
      <CartDrawer isOpen={isCartOpen} onClose={() => setIsCartOpen(false)} cartItems={cartItems} onRemoveItem={removeFromCart} onClearCart={clearCart} />
      <EditorialSyllabusModal isOpen={Boolean(selectedForSyllabus)} onClose={() => setSelectedForSyllabus(null)} playbook={selectedForSyllabus} onAddToCart={addToCart} onAskAi={askAi} onEnroll={handleEnroll} />
      <ExecutiveChatDrawer isOpen={isAiOpen} onClose={() => setIsAiOpen(false)} activePlaybook={selectedForAi} onClearContext={() => setSelectedForAi(null)} />
      <CorporateInCompanyModal isOpen={isCorporateOpen} onClose={() => setIsCorporateOpen(false)} />
      <CheckoutModal isOpen={Boolean(selectedForCheckout)} onClose={() => setSelectedForCheckout(null)} playbook={selectedForCheckout} />
=======
      {/* DRAWERS Y MODALES */}
      <CartDrawer
        verificationStatus={verificationStatus}
        verificationError={verificationError}
        onRetryVerification={retryVerification}
        isOpen={isCartOpen}
        onClose={() => setIsCartOpen(false)}
        cartItems={cartItems}
        onRemoveItem={removeFromCart}
        onClearCart={clearCart}
        onProceedToCheckout={(items) => {
          setIsCartOpen(false);
          const practiceOnly = items.length > 0 && items.every((item) => {
            const isSample = item.origin === 'SAMPLE' || item.isSample === true || item.isDemo === true ||
              (typeof item.id === 'string' && item.id.startsWith('sample-'));
            return isSample && Number.isInteger(item.programId) && item.programId >= 1001 && item.programId <= 1006;
          });
          const checkoutItems = practiceOnly ? items : items.filter(isPlaybookPurchasable);
          if (checkoutItems.length > 0) {
            setSelectedForCheckout(checkoutItems);
          }
        }}
      />

      <EditorialSyllabusModal
        isOpen={Boolean(selectedForSyllabus)}
        onClose={() => setSelectedForSyllabus(null)}
        playbook={selectedForSyllabus}
        onAddToCart={addToCart}
        onAskAi={askAi}
        onEnroll={handleEnroll}
      />

      <ExecutiveChatDrawer
        isOpen={isAiOpen}
        onClose={() => setIsAiOpen(false)}
        activePlaybook={selectedForAi}
        onClearContext={() => setSelectedForAi(null)}
      />

      <CorporateInCompanyModal
        isOpen={isCorporateOpen}
        onClose={() => setIsCorporateOpen(false)}
      />

      <CheckoutModal
        isOpen={selectedForCheckout.length > 0}
        onClose={() => setSelectedForCheckout([])}
        items={selectedForCheckout}
        playbook={selectedForCheckout[0] || null}
      />
>>>>>>> origin/feature/danny-desarrollo
    </div>
  );
};
