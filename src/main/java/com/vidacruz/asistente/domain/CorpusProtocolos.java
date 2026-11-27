package com.vidacruz.asistente.domain;

import java.util.List;

public final class CorpusProtocolos {

    private CorpusProtocolos() {
    }

    public static List<FragmentoProtocolo> fragmentos() {
        String t1 = "Crisis Hipertensiva, manejo inicial";
        String t2 = "Sepsis, identificación temprana (qSOFA)";
        String t3 = "Deshidratación pediátrica";

        return List.of(
                new FragmentoProtocolo("PROTO-001", t1, "Definición",
                        "Presión arterial ≥ 180/120 mmHg. Si hay daño de órgano diana es emergencia; si no, urgencia."),
                new FragmentoProtocolo("PROTO-001", t1, "Medidas iniciales",
                        "Reconfirmar la presión tras 5 minutos de reposo. No reducir la presión más de un 25% "
                                + "en la primera hora. Vigilar signos de encefalopatía."),
                new FragmentoProtocolo("PROTO-001", t1, "Contraindicaciones",
                        "Nifedipino sublingual. Reducción intravenosa rápida sin monitorización en cuidados intensivos."),

                new FragmentoProtocolo("PROTO-002", t2, "Criterios",
                        "2 o más de: frecuencia respiratoria ≥ 22, alteración del estado mental, "
                                + "presión sistólica ≤ 100 mmHg."),
                new FragmentoProtocolo("PROTO-002", t2, "Acciones iniciales",
                        "Lactato y hemocultivos antes del antibiótico. Antibiótico de amplio espectro en la primera "
                                + "hora. Fluidoterapia con 30 ml/kg de cristaloides si hay hipotensión o lactato ≥ 4."),

                new FragmentoProtocolo("PROTO-003", t3, "Clasificación",
                        "Leve (pérdida 3-5% del peso), moderada (5-8%), severa (>8% o alteración del estado mental)."),
                new FragmentoProtocolo("PROTO-003", t3, "Rehidratación",
                        "Leve o moderada sin vómito → solución oral 50 ml/kg en 4 horas. "
                                + "Severa → vía intravenosa, bolo de 20 ml/kg."));
    }
}