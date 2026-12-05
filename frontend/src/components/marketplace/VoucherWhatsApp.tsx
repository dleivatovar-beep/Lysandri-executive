import { useState } from 'react';
import { MessageCircle, ExternalLink } from 'lucide-react';

export function VoucherWhatsApp({ message }: { message: string }) {
  const [showReminder, setShowReminder] = useState(false);
  return <section className="lx-voucher" aria-label="Comprobante de transferencia">
    <button type="button" className="lx-checkout-whatsapp-action" onClick={() => setShowReminder(true)}>
      <MessageCircle size={16} />
      <span>Enviar comprobante por WhatsApp</span>
      <ExternalLink size={14} />
    </button>
    {showReminder && <div role="status">
      <p><strong>Primero envía la foto de tu voucher en el chat de WhatsApp.</strong> Después envía el mensaje con los datos de tu orden para que podamos revisar el pago.</p>
      <button type="button" className="lx-checkout-secondary-action" onClick={() => {
        window.open(`https://wa.me/51954111044?text=${encodeURIComponent(message)}`, '_blank', 'noopener,noreferrer');
      }}>Abrir WhatsApp</button>
    </div>}
  </section>;
}
