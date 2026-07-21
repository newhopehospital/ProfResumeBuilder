package com.profresumebuilder.service;

import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.profresumebuilder.exception.ValidationException;
import com.profresumebuilder.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.List;

@Service
public class PdfService {

    private static final Logger log = LoggerFactory.getLogger(PdfService.class);
    private final ResumeService resumeService;

    public PdfService(ResumeService resumeService) {
        this.resumeService = resumeService;
    }

    // Shared colours
    private static final DeviceRgb TEXT      = new DeviceRgb(15,  23,  42);
    private static final DeviceRgb SECONDARY = new DeviceRgb(71,  85,  105);
    private static final DeviceRgb MUTED     = new DeviceRgb(100, 116, 139);
    private static final DeviceRgb WHITE     = new DeviceRgb(255, 255, 255);

    // ── Entry Point ──────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public byte[] generateResumePdf(String resumeId) {
        log.info("Generating PDF for resume: {}", resumeId);
        Resume resume = resumeService.getResumeById(resumeId);
        if (resume.getPersonalInfo() == null)
            throw new ValidationException("Cannot generate PDF: Personal info is missing.");

        ResumeSettings s = resume.getSettings() != null ? resume.getSettings() : new ResumeSettings();

        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            PdfDocument pdf = new PdfDocument(new PdfWriter(out));
            Document doc = new Document(pdf, resolvePageSize(s.getPageSize()));

            float[] mg = resolveMargins(s.getMargins());

            float scale = switch (s.getFontSize() != null ? s.getFontSize() : "standard") {
                case "compact"  -> 0.88f;
                case "spacious" -> 1.12f;
                default          -> 1.0f;
            };

            PdfFont[] fonts = resolveFonts(s.getFontPair());
            PdfFont display = fonts[0], body = fonts[1];

            DeviceRgb primary = hexToRgb(s.getPrimaryColor() != null ? s.getPrimaryColor() : "#1E3A8A");
            DeviceRgb accent  = hexToRgb(s.getAccentColor()  != null ? s.getAccentColor()  : "#F5A623");

            String tpl = s.getTemplateId() != null ? s.getTemplateId() : "modern";
            switch (tpl) {
                case "executive" -> buildExecutive(doc, resume, display, body, primary, accent, scale, mg);
                case "creative"  -> buildCreative(doc, resume, display, body, primary, accent, scale, mg);
                case "minimal"   -> buildMinimal(doc, resume, display, body, primary, scale, mg);
                case "ats"       -> buildAts(doc, resume, display, body, scale, mg);
                default          -> buildModern(doc, resume, display, body, primary, accent, scale, mg);
            }

            doc.close();
            log.info("PDF ({} template) — {} bytes", tpl, out.size());
            return out.toByteArray();

        } catch (ValidationException ve) {
            throw ve;
        } catch (Exception e) {
            log.error("PDF error: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to generate PDF.", e);
        }
    }

    // ════════════════════════════════════════════════════════════════════
    //  TEMPLATE 1 — MODERN
    // ════════════════════════════════════════════════════════════════════
    private void buildModern(Document doc, Resume r, PdfFont display, PdfFont body,
                             DeviceRgb primary, DeviceRgb accent, float sc, float[] mg) throws Exception {
        doc.setMargins(mg[0], mg[1], mg[2], mg[3]);
        PersonalInfo pi = r.getPersonalInfo();

        doc.add(new Paragraph(pi.getFullName())
                .setFont(display).setFontSize(26*sc).setFontColor(primary)
                .setTextAlignment(TextAlignment.CENTER).setMarginBottom(4));
        doc.add(contactRow(pi, body, 9*sc, SECONDARY));
        addRule(doc, accent, 2);

        if (pi.getSummary() != null) {
            secTitle(doc, "Professional Summary", display, primary, 11*sc);
            doc.add(new Paragraph(pi.getSummary()).setFont(body).setFontSize(10*sc)
                    .setFontColor(TEXT).setTextAlignment(TextAlignment.JUSTIFIED).setMarginBottom(6));
        }
        if (has(r.getExperiences())) {
            secTitle(doc, "Work Experience", display, primary, 11*sc);
            for (Experience e : r.getExperiences()) expModern(doc, e, display, body, primary, sc);
        }
        if (has(r.getEducations())) {
            secTitle(doc, "Education", display, primary, 11*sc);
            for (Education e : r.getEducations()) eduStd(doc, e, display, body, primary, sc);
        }
        if (has(r.getSkills())) {
            secTitle(doc, "Skills", display, primary, 11*sc);
            skillGrid(doc, r.getSkills(), body, primary, sc);
        }
        if (r.getSignature() != null) sig(doc, r.getSignature(), display, body, primary, sc);
    }

    // ════════════════════════════════════════════════════════════════════
    //  TEMPLATE 2 — EXECUTIVE (full-width navy header bar)
    // ════════════════════════════════════════════════════════════════════
    private void buildExecutive(Document doc, Resume r, PdfFont display, PdfFont body,
                                DeviceRgb primary, DeviceRgb accent, float sc, float[] mg) throws Exception {
        doc.setMargins(0, 0, 40, 0);
        PersonalInfo pi = r.getPersonalInfo();

        // Full-width header
        Table hdr = new Table(UnitValue.createPercentArray(new float[]{1}))
                .setWidth(UnitValue.createPercentValue(100)).setBorder(Border.NO_BORDER);
        Cell hc = new Cell().setBorder(Border.NO_BORDER).setBackgroundColor(primary)
                .setPadding(28).setPaddingLeft(50).setPaddingRight(50);
        hc.add(new Paragraph(pi.getFullName()).setFont(display).setFontSize(28*sc)
                .setFontColor(WHITE).setMarginBottom(6));
        hc.add(contactRow(pi, body, 9*sc, WHITE));
        hdr.addCell(hc);
        doc.add(hdr);
        doc.setMargins(28, 50, 40, 50);

        if (pi.getSummary() != null) {
            execTitle(doc, "Executive Summary", display, primary, accent, sc);
            doc.add(new Paragraph(pi.getSummary()).setFont(body).setFontSize(10*sc)
                    .setFontColor(TEXT).setTextAlignment(TextAlignment.JUSTIFIED).setMarginBottom(6));
        }
        if (has(r.getExperiences())) {
            execTitle(doc, "Professional Experience", display, primary, accent, sc);
            for (Experience e : r.getExperiences()) expModern(doc, e, display, body, primary, sc);
        }
        if (has(r.getEducations())) {
            execTitle(doc, "Education", display, primary, accent, sc);
            for (Education e : r.getEducations()) eduStd(doc, e, display, body, primary, sc);
        }
        if (has(r.getSkills())) {
            execTitle(doc, "Core Competencies", display, primary, accent, sc);
            skillPills(doc, r.getSkills(), body, primary, sc);
        }
        if (r.getSignature() != null) sig(doc, r.getSignature(), display, body, primary, sc);
    }

    // ════════════════════════════════════════════════════════════════════
    //  TEMPLATE 3 — CREATIVE (bold name + accent underline bar)
    // ════════════════════════════════════════════════════════════════════
    private void buildCreative(Document doc, Resume r, PdfFont display, PdfFont body,
                               DeviceRgb primary, DeviceRgb accent, float sc, float[] mg) throws Exception {
        doc.setMargins(mg[0], mg[1], mg[2], mg[3]);
        PersonalInfo pi = r.getPersonalInfo();

        doc.add(new Paragraph(pi.getFullName())
                .setFont(display).setFontSize(30*sc).setFontColor(primary).setMarginBottom(2));

        // Accent underline bar under name
        Table bar = new Table(UnitValue.createPercentArray(new float[]{1}))
                .setWidth(UnitValue.createPercentValue(45)).setBorder(Border.NO_BORDER).setMarginBottom(8);
        bar.addCell(new Cell().setBorder(Border.NO_BORDER)
                .setBorderBottom(new SolidBorder(accent, 4)).setPadding(0));
        doc.add(bar);

        doc.add(contactRow(pi, body, 9*sc, SECONDARY));

        if (pi.getSummary() != null) {
            creativeTitle(doc, "About Me", display, accent, sc);
            doc.add(new Paragraph(pi.getSummary()).setFont(body).setFontSize(10*sc)
                    .setFontColor(TEXT).setTextAlignment(TextAlignment.JUSTIFIED).setMarginBottom(6));
        }
        if (has(r.getExperiences())) {
            creativeTitle(doc, "Experience", display, accent, sc);
            for (Experience e : r.getExperiences()) expCreative(doc, e, display, body, primary, accent, sc);
        }
        if (has(r.getEducations())) {
            creativeTitle(doc, "Education", display, accent, sc);
            for (Education e : r.getEducations()) eduStd(doc, e, display, body, primary, sc);
        }
        if (has(r.getSkills())) {
            creativeTitle(doc, "Skills", display, accent, sc);
            skillPills(doc, r.getSkills(), body, accent, sc);
        }
        if (r.getSignature() != null) sig(doc, r.getSignature(), display, body, primary, sc);
    }

    // ════════════════════════════════════════════════════════════════════
    //  TEMPLATE 4 — MINIMAL (clean, generous whitespace)
    // ════════════════════════════════════════════════════════════════════
    private void buildMinimal(Document doc, Resume r, PdfFont display, PdfFont body,
                              DeviceRgb primary, float sc, float[] mg) throws Exception {
        doc.setMargins(mg[0]+20, mg[1]+14, mg[2]+20, mg[3]+14);
        PersonalInfo pi = r.getPersonalInfo();

        doc.add(new Paragraph(pi.getFullName())
                .setFont(display).setFontSize(22*sc).setFontColor(TEXT).setMarginBottom(4));
        doc.add(contactRow(pi, body, 8.5f*sc, SECONDARY));
        addRule(doc, new DeviceRgb(210, 210, 210), 1);

        if (pi.getSummary() != null) {
            minTitle(doc, "Summary", body, sc);
            doc.add(new Paragraph(pi.getSummary()).setFont(body).setFontSize(10*sc)
                    .setFontColor(TEXT).setTextAlignment(TextAlignment.JUSTIFIED).setMarginBottom(10));
        }
        if (has(r.getExperiences())) {
            minTitle(doc, "Experience", body, sc);
            for (Experience e : r.getExperiences()) expMinimal(doc, e, display, body, sc);
        }
        if (has(r.getEducations())) {
            minTitle(doc, "Education", body, sc);
            for (Education e : r.getEducations()) eduStd(doc, e, display, body, primary, sc);
        }
        if (has(r.getSkills())) {
            minTitle(doc, "Skills", body, sc);
            skillInline(doc, r.getSkills(), body, sc);
        }
        if (r.getSignature() != null) sig(doc, r.getSignature(), display, body, primary, sc);
    }

    // ════════════════════════════════════════════════════════════════════
    //  TEMPLATE 5 — ATS CLASSIC (no colour, plain text, max compatibility)
    // ════════════════════════════════════════════════════════════════════
    private void buildAts(Document doc, Resume r, PdfFont display, PdfFont body, float sc, float[] mg) throws Exception {
        doc.setMargins(mg[0]-4, mg[1], mg[2]-4, mg[3]);
        PersonalInfo pi = r.getPersonalInfo();
        DeviceRgb black = new DeviceRgb(0, 0, 0);

        doc.add(new Paragraph(pi.getFullName())
                .setFont(display).setFontSize(16*sc).setFontColor(black).setBold()
                .setTextAlignment(TextAlignment.CENTER).setMarginBottom(4));
        doc.add(contactRow(pi, body, 9*sc, black));

        if (pi.getSummary() != null) {
            atsTitle(doc, "PROFESSIONAL SUMMARY", body, sc);
            doc.add(new Paragraph(pi.getSummary()).setFont(body).setFontSize(10*sc)
                    .setFontColor(black).setMarginBottom(6));
        }
        if (has(r.getExperiences())) {
            atsTitle(doc, "WORK EXPERIENCE", body, sc);
            for (Experience e : r.getExperiences()) expAts(doc, e, body, black, sc);
        }
        if (has(r.getEducations())) {
            atsTitle(doc, "EDUCATION", body, sc);
            for (Education e : r.getEducations()) eduAts(doc, e, body, black, sc);
        }
        if (has(r.getSkills())) {
            atsTitle(doc, "SKILLS", body, sc);
            skillAts(doc, r.getSkills(), body, black, sc);
        }
        if (r.getSignature() != null) sig(doc, r.getSignature(), display, body, black, sc);
    }

    // ════════════════════════════════════════════════════════════════════
    //  SECTION TITLE STYLES
    // ════════════════════════════════════════════════════════════════════
    private void secTitle(Document doc, String t, PdfFont f, DeviceRgb c, float sz) {
        doc.add(new Paragraph(t.toUpperCase()).setFont(f).setFontSize(sz).setFontColor(c)
                .setMarginTop(10).setMarginBottom(2).setBorderBottom(new SolidBorder(c, 1.5f)));
    }
    private void execTitle(Document doc, String t, PdfFont f, DeviceRgb primary, DeviceRgb accent, float sc) {
        Table tbl = new Table(UnitValue.createPercentArray(new float[]{1}))
                .setWidth(UnitValue.createPercentValue(100)).setBorder(Border.NO_BORDER).setMarginTop(12).setMarginBottom(4);
        tbl.addCell(new Cell().setBorder(Border.NO_BORDER).setBorderLeft(new SolidBorder(accent, 4)).setPaddingLeft(10)
                .add(new Paragraph(t).setFont(f).setFontSize(11*sc).setFontColor(primary).setBold()));
        doc.add(tbl);
    }
    private void creativeTitle(Document doc, String t, PdfFont f, DeviceRgb accent, float sc) {
        doc.add(new Paragraph(t).setFont(f).setFontSize(13*sc).setFontColor(accent).setBold()
                .setMarginTop(14).setMarginBottom(4));
    }
    private void minTitle(Document doc, String t, PdfFont f, float sc) {
        doc.add(new Paragraph(t.toUpperCase()).setFont(f).setFontSize(8.5f*sc).setFontColor(SECONDARY).setBold()
                .setCharacterSpacing(1.8f).setMarginTop(16).setMarginBottom(6));
    }
    private void atsTitle(Document doc, String t, PdfFont f, float sc) {
        doc.add(new Paragraph(t).setFont(f).setFontSize(10*sc).setFontColor(new DeviceRgb(0,0,0)).setBold()
                .setMarginTop(10).setMarginBottom(3).setBorderBottom(new SolidBorder(new DeviceRgb(0,0,0), 1)));
    }

    // ════════════════════════════════════════════════════════════════════
    //  EXPERIENCE BLOCKS
    // ════════════════════════════════════════════════════════════════════
    private void expModern(Document doc, Experience e, PdfFont display, PdfFont body, DeviceRgb primary, float sc) {
        Table t = twoCol();
        t.addCell(left().add(new Paragraph(e.getJobTitle()).setFont(display).setFontSize(10*sc).setFontColor(TEXT).setMarginBottom(1))
                .add(new Paragraph(e.getCompany()).setFont(body).setFontSize(9*sc).setFontColor(SECONDARY).setItalic()));
        t.addCell(right().add(new Paragraph(dr(e)).setFont(body).setFontSize(8.5f*sc).setFontColor(MUTED).setTextAlignment(TextAlignment.RIGHT)));
        doc.add(t);
        doc.add(new Paragraph(e.getDescription()).setFont(body).setFontSize(9.5f*sc)
                .setFontColor(TEXT).setTextAlignment(TextAlignment.JUSTIFIED).setMarginTop(3).setMarginBottom(6).setMarginLeft(8));
    }
    private void expCreative(Document doc, Experience e, PdfFont display, PdfFont body, DeviceRgb primary, DeviceRgb accent, float sc) {
        Table t = twoCol();
        t.addCell(left().add(new Paragraph(e.getJobTitle()).setFont(display).setFontSize(11*sc).setFontColor(primary).setMarginBottom(1))
                .add(new Paragraph(e.getCompany()).setFont(body).setFontSize(9*sc).setFontColor(accent)));
        t.addCell(right().add(new Paragraph(dr(e)).setFont(body).setFontSize(8.5f*sc).setFontColor(MUTED).setTextAlignment(TextAlignment.RIGHT)));
        doc.add(t);
        doc.add(new Paragraph(e.getDescription()).setFont(body).setFontSize(9.5f*sc)
                .setFontColor(TEXT).setTextAlignment(TextAlignment.JUSTIFIED).setMarginTop(3).setMarginBottom(8).setMarginLeft(8));
    }
    private void expMinimal(Document doc, Experience e, PdfFont display, PdfFont body, float sc) {
        doc.add(new Paragraph(e.getJobTitle() + " — " + e.getCompany())
                .setFont(body).setFontSize(10*sc).setFontColor(TEXT).setBold().setMarginBottom(1));
        doc.add(new Paragraph(dr(e)).setFont(body).setFontSize(8.5f*sc).setFontColor(MUTED).setMarginBottom(3));
        doc.add(new Paragraph(e.getDescription()).setFont(body).setFontSize(9.5f*sc)
                .setFontColor(TEXT).setTextAlignment(TextAlignment.JUSTIFIED).setMarginBottom(10));
    }
    private void expAts(Document doc, Experience e, PdfFont body, DeviceRgb color, float sc) {
        doc.add(new Paragraph(e.getJobTitle() + " | " + e.getCompany() + " | " + dr(e))
                .setFont(body).setFontSize(10*sc).setFontColor(color).setBold().setMarginBottom(2));
        doc.add(new Paragraph(e.getDescription()).setFont(body).setFontSize(10*sc).setFontColor(color).setMarginBottom(6));
    }

    // ════════════════════════════════════════════════════════════════════
    //  EDUCATION BLOCKS
    // ════════════════════════════════════════════════════════════════════
    private void eduStd(Document doc, Education e, PdfFont display, PdfFont body, DeviceRgb primary, float sc) {
        Table t = twoCol();
        t.addCell(left().add(new Paragraph(e.getDegree() + " in " + e.getFieldOfStudy())
                .setFont(display).setFontSize(10*sc).setFontColor(TEXT).setMarginBottom(1))
                .add(new Paragraph(e.getSchool()).setFont(body).setFontSize(9*sc).setFontColor(SECONDARY).setItalic()));
        String end = e.isCurrentlyStudying() ? "Present" : String.valueOf(e.getEndYear());
        String gpa = e.getGpa() != null ? "\nGPA: " + e.getGpa() : "";
        t.addCell(right().add(new Paragraph(e.getStartYear() + " – " + end + gpa)
                .setFont(body).setFontSize(8.5f*sc).setFontColor(MUTED).setTextAlignment(TextAlignment.RIGHT)));
        doc.add(t);
    }
    private void eduAts(Document doc, Education e, PdfFont body, DeviceRgb color, float sc) {
        String end = e.isCurrentlyStudying() ? "Present" : String.valueOf(e.getEndYear());
        doc.add(new Paragraph(e.getDegree() + " in " + e.getFieldOfStudy() + " | " + e.getSchool() + " | " + e.getStartYear() + " – " + end)
                .setFont(body).setFontSize(10*sc).setFontColor(color).setBold().setMarginBottom(6));
    }

    // ════════════════════════════════════════════════════════════════════
    //  SKILL LAYOUTS
    // ════════════════════════════════════════════════════════════════════
    private void skillGrid(Document doc, List<Skill> skills, PdfFont body, DeviceRgb primary, float sc) {
        int cols = 3;
        Table t = new Table(UnitValue.createPercentArray(new float[]{33.33f,33.33f,33.33f}))
                .setWidth(UnitValue.createPercentValue(100)).setBorder(Border.NO_BORDER).setMarginTop(4);
        for (Skill sk : skills) {
            t.addCell(new Cell().setBorder(new SolidBorder(hexToRgb("#BFDBFE"),1))
                    .setBackgroundColor(hexToRgb("#EFF6FF")).setPadding(6).setMargin(3)
                    .add(new Paragraph(sk.getName()).setFont(body).setFontSize(9*sc).setFontColor(TEXT).setMarginBottom(1))
                    .add(new Paragraph(dots(sk.getProficiencyLevel())).setFont(body).setFontSize(8*sc).setFontColor(primary)));
        }
        int rem = skills.size() % cols;
        if (rem != 0) for (int i = 0; i < cols-rem; i++) t.addCell(new Cell().setBorder(Border.NO_BORDER));
        doc.add(t);
    }
    private void skillPills(Document doc, List<Skill> skills, PdfFont body, DeviceRgb color, float sc) {
        StringBuilder sb = new StringBuilder();
        for (Skill sk : skills) { if (!sb.isEmpty()) sb.append("  ·  "); sb.append(sk.getName()); }
        doc.add(new Paragraph(sb.toString()).setFont(body).setFontSize(9.5f*sc).setFontColor(color).setMarginBottom(6));
    }
    private void skillInline(Document doc, List<Skill> skills, PdfFont body, float sc) {
        StringBuilder sb = new StringBuilder();
        for (Skill sk : skills) { if (!sb.isEmpty()) sb.append(" · "); sb.append(sk.getName()); }
        doc.add(new Paragraph(sb.toString()).setFont(body).setFontSize(10*sc).setFontColor(TEXT).setMarginBottom(6));
    }
    private void skillAts(Document doc, List<Skill> skills, PdfFont body, DeviceRgb color, float sc) {
        StringBuilder sb = new StringBuilder();
        for (Skill sk : skills) { if (!sb.isEmpty()) sb.append(", "); sb.append(sk.getName()); }
        doc.add(new Paragraph(sb.toString()).setFont(body).setFontSize(10*sc).setFontColor(color).setMarginBottom(6));
    }

    // ════════════════════════════════════════════════════════════════════
    //  SIGNATURE
    // ════════════════════════════════════════════════════════════════════
    private void sig(Document doc, Signature sig, PdfFont display, PdfFont body, DeviceRgb primary, float sc) throws Exception {
        doc.add(new Paragraph("\n").setMarginTop(16));
        addRule(doc, new DeviceRgb(210, 210, 210), 1);
        doc.add(new Paragraph("Signature").setFont(body).setFontSize(8*sc).setFontColor(MUTED).setMarginBottom(5));
        if (sig.getSignatureType() == SignatureType.TYPED && sig.getSignatoryName() != null) {
            doc.add(new Paragraph(sig.getSignatoryName()).setFont(display).setFontSize(22*sc)
                    .setFontColor(primary).setItalic().setMarginBottom(2));
        } else if (sig.getSignatureType() == SignatureType.IMAGE && sig.getImageData() != null) {
            String data = sig.getImageData();
            if (data.startsWith("data:image")) data = data.split(",", 2)[1];
            Image img = new Image(ImageDataFactory.create(Base64.getDecoder().decode(data)))
                    .setWidth(150).setHeight(55).setHorizontalAlignment(HorizontalAlignment.LEFT);
            doc.add(img);
            if (sig.getSignatoryName() != null && !sig.getSignatoryName().isBlank())
                doc.add(new Paragraph(sig.getSignatoryName()).setFont(body).setFontSize(10*sc)
                        .setFontColor(SECONDARY).setMarginTop(2));
        }
        if (sig.isShowDate() && sig.getDateLabel() != null)
            doc.add(new Paragraph(sig.getDateLabel()).setFont(body).setFontSize(8.5f*sc).setFontColor(MUTED));
    }

    // ════════════════════════════════════════════════════════════════════
    //  FONT RESOLUTION
    // ════════════════════════════════════════════════════════════════════
    private PdfFont[] resolveFonts(String pair) throws Exception {
        return switch (pair != null ? pair : "default") {
            case "times-helvetica"   -> new PdfFont[]{ PdfFontFactory.createFont("Times-Roman"),     PdfFontFactory.createFont("Helvetica") };
            case "times-courier"     -> new PdfFont[]{ PdfFontFactory.createFont("Times-BoldItalic"),PdfFontFactory.createFont("Helvetica") };
            case "courier-mono"      -> new PdfFont[]{ PdfFontFactory.createFont("Courier-Bold"),    PdfFontFactory.createFont("Courier") };
            case "helvetica-only"    -> new PdfFont[]{ PdfFontFactory.createFont("Helvetica-Bold"),  PdfFontFactory.createFont("Helvetica") };
            case "times-only"        -> new PdfFont[]{ PdfFontFactory.createFont("Times-Bold"),      PdfFontFactory.createFont("Times-Roman") };
            default                  -> new PdfFont[]{ PdfFontFactory.createFont("Helvetica-Bold"),  PdfFontFactory.createFont("Helvetica") };
        };
    }

    // ════════════════════════════════════════════════════════════════════
    //  HELPERS
    // ════════════════════════════════════════════════════════════════════
    // ── Page size resolution ─────────────────────────────────────────────
    private PageSize resolvePageSize(String size) {
        return switch (size != null ? size.toUpperCase() : "A4") {
            case "LETTER" -> PageSize.LETTER;
            case "LEGAL"  -> PageSize.LEGAL;
            default       -> PageSize.A4;
        };
    }

    // Returns [top, right, bottom, left] margins in points
    private float[] resolveMargins(String m) {
        return switch (m != null ? m : "standard") {
            case "compact"     -> new float[]{ 28f, 36f, 28f, 36f };
            case "comfortable" -> new float[]{ 56f, 64f, 56f, 64f };
            default            -> new float[]{ 40f, 50f, 40f, 50f };
        };
    }

    private DeviceRgb hexToRgb(String hex) {
        try {
            hex = hex.replace("#","");
            return new DeviceRgb(
                Integer.parseInt(hex.substring(0,2),16),
                Integer.parseInt(hex.substring(2,4),16),
                Integer.parseInt(hex.substring(4,6),16));
        } catch (Exception e) { return new DeviceRgb(30,64,175); }
    }

    private void addRule(Document doc, DeviceRgb color, float width) {
        Table t = new Table(UnitValue.createPercentArray(new float[]{1}))
                .setWidth(UnitValue.createPercentValue(100)).setBorder(Border.NO_BORDER).setMarginBottom(8);
        t.addCell(new Cell().setBorderBottom(new SolidBorder(color,width))
                .setBorderTop(Border.NO_BORDER).setBorderLeft(Border.NO_BORDER).setBorderRight(Border.NO_BORDER));
        doc.add(t);
    }

    private Paragraph contactRow(PersonalInfo p, PdfFont font, float size, DeviceRgb color) {
        StringBuilder sb = new StringBuilder();
        if (p.getPhone()    != null && !p.getPhone().isBlank())    sb.append(p.getPhone());
        if (p.getEmail()    != null && !p.getEmail().isBlank())    { if (!sb.isEmpty()) sb.append("  ·  "); sb.append(p.getEmail()); }
        if (p.getAddress()  != null && !p.getAddress().isBlank())  { if (!sb.isEmpty()) sb.append("  ·  "); sb.append(p.getAddress()); }
        if (p.getLinkedIn() != null && !p.getLinkedIn().isBlank()) { if (!sb.isEmpty()) sb.append("  ·  "); sb.append(p.getLinkedIn()); }
        if (p.getGithub()   != null && !p.getGithub().isBlank())   { if (!sb.isEmpty()) sb.append("  ·  "); sb.append(p.getGithub()); }
        return new Paragraph(sb.toString()).setFont(font).setFontSize(size)
                .setFontColor(color).setTextAlignment(TextAlignment.CENTER).setMarginBottom(6);
    }

    private Table twoCol() {
        return new Table(UnitValue.createPercentArray(new float[]{70,30}))
                .setWidth(UnitValue.createPercentValue(100)).setBorder(Border.NO_BORDER).setMarginTop(6);
    }
    private Cell left()  { return new Cell().setBorder(Border.NO_BORDER); }
    private Cell right() { return new Cell().setBorder(Border.NO_BORDER); }

    private String dr(Experience e) {
        String s = e.getStartDate() != null && e.getStartDate().length()>=7 ? e.getStartDate().substring(0,7) : (e.getStartDate()!=null?e.getStartDate():"");
        String end = e.isCurrentlyWorking() ? "Present" : (e.getEndDate()!=null&&e.getEndDate().length()>=7?e.getEndDate().substring(0,7):(e.getEndDate()!=null?e.getEndDate():""));
        return s + " – " + end;
    }

    private String dots(ProficiencyLevel l) {
        if (l==null) return "";
        return switch(l) {
            case BEGINNER     -> "⬤○○○ Beginner";
            case INTERMEDIATE -> "⬤⬤○○ Intermediate";
            case ADVANCED     -> "⬤⬤⬤○ Advanced";
            case EXPERT       -> "⬤⬤⬤⬤ Expert";
        };
    }

    private boolean has(List<?> list) { return list!=null && !list.isEmpty(); }
}
