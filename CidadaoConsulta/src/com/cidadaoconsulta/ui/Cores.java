package com.cidadaoconsulta.ui;

import java.awt.Color;
import java.awt.Font;

/**
 * Paleta de cores e tipografia definidas na Etapa 2 (seção 4 — Sistema de
 * cores e tipografia). O azul institucional identifica navegação e ações
 * primárias; verde/âmbar/vermelho são usados exclusivamente para status.
 */
public final class Cores {

    public static final Color AZUL_INSTITUCIONAL = new Color(0x1E, 0x3A, 0x5F);
    public static final Color AZUL_ESCURO = new Color(0x14, 0x28, 0x42);
    public static final Color CINZA_FUNDO = new Color(0xF4, 0xF6, 0xF8);
    public static final Color CINZA_BORDA = new Color(0xD9, 0xDE, 0xE3);
    public static final Color CINZA_TEXTO_SECUNDARIO = new Color(0x5A, 0x66, 0x73);
    public static final Color BRANCO = Color.WHITE;
    public static final Color VERDE_STATUS = new Color(0x1E, 0x7A, 0x3E);
    public static final Color AMBAR_STATUS = new Color(0xD9, 0x8A, 0x00);
    public static final Color VERMELHO_STATUS = new Color(0xB0, 0x2A, 0x2A);

    public static final Font FONTE_TITULO = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONTE_SUBTITULO = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONTE_BASE = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONTE_BASE_NEGRITO = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONTE_MENU = new Font("Segoe UI", Font.PLAIN, 14);

    private Cores() {
    }
}
