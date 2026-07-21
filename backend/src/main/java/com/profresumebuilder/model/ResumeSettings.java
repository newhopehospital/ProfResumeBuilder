package com.profresumebuilder.model;

/**
 * Embedded document — all design + export settings for a resume.
 * Phase 1: templateId, fontPair, colours, fontSize, layout
 * Phase 3: pageSize, margins
 */
public class ResumeSettings {

    // ── Phase 1 ───────────────────────────────────────────────────────────
    private String templateId   = "modern";
    private String fontPair     = "default";
    private String primaryColor = "#1E3A8A";
    private String accentColor  = "#F5A623";
    private String fontSize     = "standard";   // compact | standard | spacious
    private String layout       = "single";      // single | double

    // ── Phase 3 ───────────────────────────────────────────────────────────
    private String pageSize     = "A4";          // A4 | LETTER | LEGAL
    private String margins      = "standard";    // compact | standard | comfortable

    public ResumeSettings() {}

    public String getTemplateId()   { return templateId; }
    public void setTemplateId(String v) { this.templateId = v; }
    public String getFontPair()     { return fontPair; }
    public void setFontPair(String v) { this.fontPair = v; }
    public String getPrimaryColor() { return primaryColor; }
    public void setPrimaryColor(String v) { this.primaryColor = v; }
    public String getAccentColor()  { return accentColor; }
    public void setAccentColor(String v) { this.accentColor = v; }
    public String getFontSize()     { return fontSize; }
    public void setFontSize(String v) { this.fontSize = v; }
    public String getLayout()       { return layout; }
    public void setLayout(String v) { this.layout = v; }
    public String getPageSize()     { return pageSize; }
    public void setPageSize(String v) { this.pageSize = v; }
    public String getMargins()      { return margins; }
    public void setMargins(String v) { this.margins = v; }
}
