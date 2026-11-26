<script setup lang="ts">
import ApplianceGlyph from '@/components/ApplianceGlyph.vue'
import StarRating from '@/components/StarRating.vue'

const aparatos = [
  { tipo: 'fridge', nombre: 'Refrigeración', detalle: 'Neveras, congeladores y vitrinas' },
  { tipo: 'washer', nombre: 'Lavado', detalle: 'Lavadoras y secadoras' },
  { tipo: 'microwave', nombre: 'Cocina', detalle: 'Microondas, hornos y cocinas' },
  { tipo: 'ac', nombre: 'Climatización', detalle: 'Aires split y de ventana' },
  { tipo: 'tv', nombre: 'Electrónica', detalle: 'TV, audio y equipos pequeños' },
  { tipo: 'laptop', nombre: 'Línea blanca', detalle: 'Lavavajillas y campanas' },
]

const pasos = [
  {
    numero: '01',
    titulo: 'Registra tu equipo',
    texto: 'Crea tu cuenta, agrega marca, modelo y número de serie, y cuéntanos qué falla.',
  },
  {
    numero: '02',
    titulo: 'Recibe el diagnóstico',
    texto: 'Un técnico revisa, documenta el problema y envía la cotización con repuestos y mano de obra.',
  },
  {
    numero: '03',
    titulo: 'Aprueba y recoge',
    texto: 'Solo reparamos si apruebas. Te avisamos cuando esté listo y coordinas la entrega.',
  },
]

const seguimiento = [
  { estado: 'Recibido', fecha: '20 nov', hecho: true },
  { estado: 'Diagnóstico', fecha: '21 nov', hecho: true },
  { estado: 'Aprobado', fecha: '22 nov', hecho: true },
  { estado: 'En reparación', fecha: 'hoy', actual: true },
  { estado: 'Listo', fecha: '', hecho: false },
]
</script>

<template>
  <div class="landing">
    <section class="hero">
      <div class="container hero-grid">
        <div class="hero-copy">
          <p class="entrada">Servicio técnico de electrodomésticos · Quito</p>
          <h1 class="display-xl">
            Tu refrigerador no está viejo.<br />
            Está pidiendo un diagnóstico.
          </h1>
          <p class="lead">
            Diagnóstico claro, repuestos con garantía y un seguimiento que puedes revisar en línea.
            Sin sorpresas en la factura ni promesas que no se cumplen.
          </p>
          <div class="hero-acciones">
            <RouterLink to="/registro" class="btn btn-primary btn-lg">
              Solicitar servicio
            </RouterLink>
            <a href="#como-funciona" class="btn btn-outline btn-lg">Cómo funciona</a>
          </div>
          <ul class="garantias">
            <li>Diagnóstico en 24–48 h</li>
            <li>90 días de garantía</li>
            <li>Apruebas la cotización antes de reparar</li>
          </ul>
        </div>

        <div class="hero-visual">
          <div class="etiqueta-hero" aria-hidden="true">
            <span class="agujero" />
            <div class="etiqueta-top">
              <span class="mono">OT-2026-0148</span>
              <span class="etiqueta-estado">En reparación</span>
            </div>
            <div class="etiqueta-perforado" />
            <ApplianceGlyph type="fridge" :size="170" class="etiqueta-glyph" />
            <div class="etiqueta-datos">
              <div>
                <span>Equipo</span>
                <strong>Samsung RT38</strong>
              </div>
              <div>
                <span>Ingreso</span>
                <strong>20 nov 2026</strong>
              </div>
              <div>
                <span>Técnico</span>
                <strong>Carlos Mera</strong>
              </div>
              <div>
                <span>Promesa</span>
                <strong>28 nov 2026</strong>
              </div>
            </div>
            <div class="etiqueta-pie">
              <span class="mono">TALLER 220</span>
              <strong>$265,00</strong>
            </div>
            <span class="sello">En taller</span>
          </div>
          <p class="nota-tag">
            <span class="punto" aria-hidden="true" />
            Taller abierto · 3 técnicos en mesa
          </p>
        </div>
      </div>
    </section>

    <section class="franja" aria-label="Compromisos del taller">
      <div class="container franja-grid">
        <div><strong>Diagnóstico en 24–48 h</strong><span>Con revisión documentada</span></div>
        <div><strong>90 días de garantía</strong><span>En mano de obra y repuestos</span></div>
        <div><strong>Pago sin sorpresas</strong><span>Cotización aprobada por ti</span></div>
      </div>
    </section>

    <section id="servicios" class="section servicios">
      <div class="container">
        <div class="seccion-head">
          <h2 class="display-l">Lo que entra al taller</h2>
          <p class="lead">
            Neveras, lavadoras, microondas, aires acondicionados y electrónica de casa. Si enciende
            —o debería— lo revisamos.
          </p>
        </div>
        <div class="aparatos">
          <article v-for="aparato in aparatos" :key="aparato.nombre" class="aparato">
            <ApplianceGlyph :type="aparato.tipo" :size="58" class="aparato-glyph" />
            <div>
              <h3 class="aparato-nombre">{{ aparato.nombre }}</h3>
              <p class="small muted">{{ aparato.detalle }}</p>
            </div>
          </article>
        </div>
        <p class="nota-servicios small">
          ¿No ves tu aparato?
          <a href="mailto:hola@taller220.ec">Escríbenos y lo revisamos</a>.
        </p>
      </div>
    </section>

    <section id="como-funciona" class="section como">
      <div class="container">
        <div class="seccion-head">
          <h2 class="display-l">Tres pasos, cero sorpresas</h2>
          <p class="lead">
            El taller funciona con una regla simple: nada se repara sin tu aprobación. Así sabes qué
            se hace, cuánto cuesta y cuándo vuelve.
          </p>
        </div>
        <ol class="pasos">
          <li v-for="paso in pasos" :key="paso.numero" class="paso">
            <span class="paso-numero">{{ paso.numero }}</span>
            <h3 class="display-s">{{ paso.titulo }}</h3>
            <p class="muted">{{ paso.texto }}</p>
          </li>
        </ol>
        <div class="aviso-cotizacion">
          <span class="aviso-marca" aria-hidden="true">!</span>
          <p>
            <strong>No se mueve un destornillador sin tu aprobación.</strong>
            Recibes la cotización en tu panel y decides si sigue o no.
          </p>
        </div>
      </div>
    </section>

    <section id="seguimiento" class="section seguimiento">
      <div class="container seguimiento-grid">
        <div class="seguimiento-copy">
          <h2 class="display-l">Sabes dónde está tu equipo, siempre.</h2>
          <p class="lead">
            Cada cambio de estado queda registrado con fecha, comentario y responsable. Ves el
            diagnóstico, los repuestos, el saldo y la garantía desde tu panel.
          </p>
          <ul class="lista-check">
            <li>Historial completo de la orden, no solo el estado actual.</li>
            <li>Cotización y pagos en el mismo lugar.</li>
            <li>Garantía calculada desde la entrega.</li>
          </ul>
          <RouterLink to="/login" class="btn btn-dark">Entrar a mi taller</RouterLink>
        </div>

        <div class="mock">
          <div class="mock-head">
            <div>
              <p class="mono tiny">OT-2026-0148</p>
              <h3 class="display-s">Nevera Samsung RT38</h3>
            </div>
            <span class="mock-estado">En reparación</span>
          </div>
          <div class="mock-track">
            <div
              v-for="(item, i) in seguimiento"
              :key="item.estado"
              class="mock-paso"
              :class="{ hecho: item.hecho, actual: item.actual }"
            >
              <span class="mock-punto" aria-hidden="true">
                <span v-if="item.hecho" class="mock-check">✓</span>
                <span v-else>{{ i + 1 }}</span>
              </span>
              <span class="mock-nombre">{{ item.estado }}</span>
              <span class="mock-fecha">{{ item.fecha }}</span>
            </div>
          </div>
          <div class="mock-pie">
            <div><span>Diagnóstico</span><strong>Compresor con bobina abierta</strong></div>
            <div><span>Total</span><strong>$265,00</strong></div>
          </div>
        </div>
      </div>
    </section>

    <section class="section testimonio">
      <div class="container testimonio-grid">
        <blockquote>
          <StarRating :model-value="5" :size="20" />
          <p class="display-m">
            “Pensé que la nevera ya no daba para más. Me explicaron qué tenía, me pasaron la
            cotización y la entregaron funcionando.”
          </p>
          <footer class="small">
            <strong>Ana Torres</strong> · cliente desde 2023 · nevera Samsung
          </footer>
        </blockquote>
        <div class="testimonio-nota">
          <p class="mono tiny">LO QUE NOS PIDEN</p>
          <p class="display-s">“Que me digan la verdad y que dure.”</p>
          <p class="small muted">
            Por eso documentamos cada diagnóstico y respaldamos la reparación con 90 días de
            garantía.
          </p>
        </div>
      </div>
    </section>

    <section class="cta-final">
      <div class="container cta-grid">
        <div>
          <h2 class="display-l">Tu equipo no necesita reemplazo.<br />Necesita un buen diagnóstico.</h2>
          <p class="lead">
            Crea tu cuenta, registra el aparato y cuéntanos qué pasa. El resto lo coordinamos
            nosotros.
          </p>
        </div>
        <div class="cta-acciones">
          <RouterLink to="/registro" class="btn btn-primary btn-lg">Solicitar servicio</RouterLink>
          <RouterLink to="/login" class="btn btn-outline btn-lg cta-secundario">Ya tengo cuenta</RouterLink>
        </div>
      </div>
    </section>
  </div>
</template>

<style scoped>
.hero {
  position: relative;
  overflow: hidden;
  border-bottom: 1px solid var(--linea);
}

.hero::before {
  content: '';
  position: absolute;
  top: 0;
  right: 0;
  bottom: 0;
  width: 42%;
  background: var(--verde);
}

.hero-grid {
  position: relative;
  display: grid;
  grid-template-columns: 1.08fr 0.92fr;
  gap: clamp(2rem, 5vw, 5rem);
  align-items: center;
  padding-block: clamp(3rem, 7vw, 6rem);
}

.entrada {
  display: flex;
  align-items: center;
  gap: 0.55rem;
  margin-bottom: 1.1rem;
  color: var(--tinta-50);
  font-size: 0.78rem;
  font-weight: 600;
}

.entrada::before {
  content: '';
  width: 1.7rem;
  height: 2px;
  background: var(--mostaza);
}

.hero-copy h1 {
  max-width: 15ch;
}

.hero-copy .lead {
  margin-top: 1.3rem;
  max-width: 48ch;
}

.hero-acciones {
  display: flex;
  flex-wrap: wrap;
  gap: 0.7rem;
  margin-top: 1.8rem;
}

.garantias {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0.55rem 1.2rem;
  margin: 2rem 0 0;
  padding: 0;
  list-style: none;
}

.garantias li {
  position: relative;
  padding-left: 1.15rem;
  color: var(--tinta-70);
  font-size: 0.82rem;
}

.garantias li::before {
  content: '✓';
  position: absolute;
  left: 0;
  color: var(--verde);
  font-weight: 750;
}

.hero-visual {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 1rem;
  color: var(--hueso);
}

.etiqueta-hero {
  position: relative;
  width: min(100%, 370px);
  padding: 1.15rem 1.3rem 1.05rem 1.8rem;
  background: var(--papel);
  border: 2px solid var(--tinta);
  color: var(--tinta);
  box-shadow: 8px 8px 0 rgba(27, 31, 26, 0.88);
  clip-path: polygon(0 0, calc(100% - 22px) 0, 100% 22px, 100% 100%, 0 100%);
  transform: rotate(-1.5deg);
  animation: stamp-in 0.6s ease-out both;
}

.agujero {
  position: absolute;
  top: 1.35rem;
  left: 0.62rem;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: var(--verde);
  box-shadow: inset 0 2px 2px rgba(0, 0, 0, 0.45);
}

.etiqueta-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.5rem;
  font-size: 0.74rem;
  font-weight: 650;
}

.etiqueta-estado {
  padding: 0.18rem 0.5rem;
  background: var(--mostaza-palida);
  border: 1px solid #8a6100;
  border-radius: 999px;
  color: #7a5600;
  font-size: 0.68rem;
}

.etiqueta-perforado {
  margin: 0.55rem 0 0.25rem;
  border-top: 1px dashed var(--linea-fuerte);
}

.etiqueta-glyph {
  margin: 0.2rem auto 0.5rem;
  color: var(--verde-oscuro);
}

.etiqueta-datos {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0.55rem 0.9rem;
  padding-top: 0.7rem;
  border-top: 1px solid var(--linea);
}

.etiqueta-datos div {
  display: flex;
  flex-direction: column;
  gap: 0.02rem;
}

.etiqueta-datos span,
.mock-pie span {
  color: var(--tinta-50);
  font-size: 0.64rem;
  font-weight: 600;
  letter-spacing: 0.03em;
}

.etiqueta-datos strong {
  font-size: 0.78rem;
}

.etiqueta-pie {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 0.8rem;
  padding-top: 0.6rem;
  border-top: 1.5px solid var(--tinta);
  font-size: 0.9rem;
}

.etiqueta-pie strong {
  font-family: var(--fuente-display);
  font-size: 1.15rem;
}

.sello {
  position: absolute;
  right: 1.1rem;
  bottom: 3.4rem;
  padding: 0.22rem 0.45rem;
  border: 2px solid var(--rojo);
  border-radius: 2px;
  color: var(--rojo);
  font-family: var(--fuente-mono);
  font-size: 0.65rem;
  font-weight: 600;
  letter-spacing: 0.1em;
  text-transform: uppercase;
  transform: rotate(-8deg);
  opacity: 0.78;
}

.nota-tag {
  display: inline-flex;
  align-items: center;
  gap: 0.45rem;
  font-size: 0.76rem;
  color: rgba(239, 240, 231, 0.78);
}

.punto {
  width: 0.45rem;
  height: 0.45rem;
  border-radius: 50%;
  background: var(--mostaza);
  box-shadow: 0 0 0 3px rgba(227, 167, 47, 0.18);
}

.franja {
  background: var(--tinta);
  color: var(--hueso);
}

.franja-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
}

.franja-grid > div {
  display: flex;
  flex-direction: column;
  gap: 0.1rem;
  padding: 0.95rem 1.2rem;
  border-left: 1px solid rgba(239, 240, 231, 0.16);
}

.franja-grid > div:first-child {
  border-left: 0;
  padding-left: 0;
}

.franja-grid strong {
  font-size: 0.85rem;
}

.franja-grid span {
  color: rgba(239, 240, 231, 0.5);
  font-size: 0.72rem;
}

.seccion-head {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1.5rem 3rem;
  align-items: end;
  margin-bottom: clamp(1.8rem, 4vw, 3rem);
}

.seccion-head .lead {
  justify-self: end;
  max-width: 46ch;
  font-size: 0.98rem;
}

.aparatos {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 0 2rem;
  border-top: 1px solid var(--linea);
}

.aparato {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1.35rem 0;
  border-bottom: 1px solid var(--linea);
}

.aparato-glyph {
  flex: none;
  color: var(--verde);
}

.aparato-nombre {
  font-family: var(--fuente-sans);
  font-size: 0.96rem;
  font-weight: 700;
  letter-spacing: 0;
}

.nota-servicios {
  margin-top: 1rem;
  color: var(--tinta-50);
}

.como {
  background: var(--verde-palido);
  border-block: 1px solid var(--linea);
}

.pasos {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 2rem;
  margin: 0;
  padding: 0;
  list-style: none;
}

.paso {
  display: flex;
  flex-direction: column;
  gap: 0.55rem;
  padding-top: 1rem;
  border-top: 2px solid var(--verde);
}

.paso-numero {
  color: var(--verde);
  font-family: var(--fuente-display);
  font-size: 2.8rem;
  font-weight: 600;
  line-height: 0.9;
  font-variation-settings: 'opsz' 72;
}

.paso p {
  font-size: 0.9rem;
  line-height: 1.5;
}

.aviso-cotizacion {
  display: flex;
  align-items: flex-start;
  gap: 0.9rem;
  max-width: 52rem;
  margin-top: 2.5rem;
  padding-top: 1.2rem;
  border-top: 1px solid var(--linea-fuerte);
}

.aviso-marca {
  display: grid;
  place-items: center;
  flex: none;
  width: 1.7rem;
  height: 1.7rem;
  background: var(--mostaza);
  border: 1.5px solid var(--tinta);
  border-radius: 50%;
  font-weight: 750;
}

.aviso-cotizacion p {
  font-size: 0.9rem;
  color: var(--tinta-70);
}

.aviso-cotizacion strong {
  color: var(--tinta);
}

.seguimiento-grid {
  display: grid;
  grid-template-columns: 0.95fr 1.05fr;
  gap: clamp(2rem, 5vw, 4.5rem);
  align-items: center;
}

.seguimiento-copy {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 1.1rem;
}

.lista-check {
  display: flex;
  flex-direction: column;
  gap: 0.45rem;
  margin: 0;
  padding: 0;
  list-style: none;
}

.lista-check li {
  position: relative;
  padding-left: 1.3rem;
  color: var(--tinta-70);
  font-size: 0.88rem;
}

.lista-check li::before {
  content: '→';
  position: absolute;
  left: 0;
  color: var(--verde);
  font-weight: 700;
}

.mock {
  padding: 1.2rem 1.3rem;
  background: var(--papel);
  border: 1.5px solid var(--tinta);
  border-radius: var(--radio);
  box-shadow: 6px 6px 0 rgba(27, 31, 26, 0.16);
}

.mock-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 1rem;
  padding-bottom: 0.8rem;
  border-bottom: 1px solid var(--linea);
}

.mock-head p {
  color: var(--tinta-50);
  margin-bottom: 0.15rem;
}

.mock-estado {
  padding: 0.18rem 0.5rem;
  background: var(--mostaza-palida);
  border: 1px solid #8a6100;
  border-radius: 999px;
  color: #7a5600;
  font-size: 0.68rem;
  font-weight: 650;
  white-space: nowrap;
}

.mock-track {
  display: flex;
  flex-direction: column;
  gap: 0;
  margin: 1rem 0;
}

.mock-paso {
  position: relative;
  display: grid;
  grid-template-columns: 1.5rem 1fr auto;
  align-items: center;
  gap: 0.55rem;
  padding: 0.42rem 0;
  color: var(--tinta-50);
  font-size: 0.82rem;
}

.mock-paso:not(:last-child)::before {
  content: '';
  position: absolute;
  top: 1.55rem;
  left: 0.72rem;
  bottom: -0.42rem;
  width: 1px;
  background: var(--linea);
}

.mock-paso.hecho:not(:last-child)::before {
  background: var(--verde);
}

.mock-punto {
  display: grid;
  place-items: center;
  width: 1.45rem;
  height: 1.45rem;
  background: var(--hueso);
  border: 1px solid var(--linea-fuerte);
  border-radius: 50%;
  font-size: 0.6rem;
  font-weight: 700;
}

.mock-paso.hecho .mock-punto {
  background: var(--verde);
  border-color: var(--verde);
  color: var(--hueso);
}

.mock-paso.actual .mock-punto {
  background: var(--mostaza);
  border-color: var(--tinta);
  color: var(--tinta);
}

.mock-paso.actual {
  color: var(--tinta);
  font-weight: 650;
}

.mock-check {
  font-size: 0.65rem;
}

.mock-fecha {
  color: var(--tinta-50);
  font-size: 0.68rem;
}

.mock-pie {
  display: grid;
  grid-template-columns: 1.4fr 1fr;
  gap: 1rem;
  padding-top: 0.8rem;
  border-top: 1px solid var(--linea);
}

.mock-pie div {
  display: flex;
  flex-direction: column;
  gap: 0.05rem;
}

.mock-pie strong {
  font-size: 0.82rem;
}

.testimonio-grid {
  display: grid;
  grid-template-columns: 1.5fr 1fr;
  gap: clamp(2rem, 5vw, 4rem);
  align-items: center;
}

blockquote {
  display: flex;
  flex-direction: column;
  gap: 1rem;
  margin: 0;
}

blockquote p {
  max-width: 24ch;
}

blockquote footer {
  color: var(--tinta-70);
}

.testimonio-nota {
  padding: 1.4rem;
  background: var(--mostaza-palida);
  border-left: 4px solid var(--mostaza);
}

.testimonio-nota .mono {
  margin-bottom: 0.6rem;
  color: #7a5600;
}

.testimonio-nota .display-s {
  margin-bottom: 0.5rem;
}

.cta-final {
  padding-block: clamp(3rem, 7vw, 5.5rem);
  background: var(--verde-oscuro);
  color: var(--hueso);
}

.cta-grid {
  display: grid;
  grid-template-columns: 1.4fr auto;
  gap: 2rem;
  align-items: center;
}

.cta-final .lead {
  margin-top: 1rem;
  max-width: 52ch;
  color: rgba(239, 240, 231, 0.68);
}

.cta-acciones {
  display: flex;
  flex-direction: column;
  gap: 0.6rem;
}

.cta-secundario {
  border-color: rgba(239, 240, 231, 0.6);
  color: var(--hueso);
}

.cta-secundario:hover {
  background: rgba(239, 240, 231, 0.1);
}

@media (max-width: 1000px) {
  .hero::before {
    display: none;
  }

  .hero-grid {
    grid-template-columns: 1fr;
  }

  .hero-visual {
    color: var(--tinta);
    align-items: flex-start;
    padding-top: 0.5rem;
  }

  .nota-tag {
    color: var(--tinta-50);
  }

  .seguimiento-grid,
  .testimonio-grid {
    grid-template-columns: 1fr;
  }

  .seccion-head {
    grid-template-columns: 1fr;
  }

  .seccion-head .lead {
    justify-self: start;
  }
}

@media (max-width: 760px) {
  .franja-grid {
    grid-template-columns: 1fr;
  }

  .franja-grid > div {
    padding: 0.65rem 0;
    border-left: 0;
    border-top: 1px solid rgba(239, 240, 231, 0.16);
  }

  .franja-grid > div:first-child {
    border-top: 0;
  }

  .aparatos {
    grid-template-columns: 1fr 1fr;
    gap: 0 1.2rem;
  }

  .pasos {
    grid-template-columns: 1fr;
    gap: 1.4rem;
  }

  .cta-grid {
    grid-template-columns: 1fr;
  }

  .cta-acciones {
    flex-direction: row;
    flex-wrap: wrap;
  }
}

@media (max-width: 520px) {
  .aparatos {
    grid-template-columns: 1fr;
  }

  .garantias {
    grid-template-columns: 1fr;
  }

  .etiqueta-hero {
    padding-left: 1.6rem;
  }

  .mock-head {
    flex-direction: column;
  }
}
</style>
