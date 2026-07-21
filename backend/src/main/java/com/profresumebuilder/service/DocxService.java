package com.profresumebuilder.service;

import com.profresumebuilder.exception.ValidationException;
import com.profresumebuilder.model.*;
import org.apache.poi.xwpf.usermodel.*;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.math.BigInteger;
import java.util.List;

/**
 * Generates a Word (.docx) version of the resume using Apache POI.
 * Clean, ATS-friendly output that mirrors the chosen PDF template style.
 */
@Service
public class DocxService {

    private static final Logger log = LoggerFactory.getLogger(DocxService.class);

    private final ResumeService resumeService;

    public DocxService(ResumeService resumeService) {
        this.resumeService = resumeService;
    }

    public byte[] generateDocx(String resumeId) {
        log.info("Generating DOCX for resume: {}", resumeId);
        Resume r = resumeService.getResumeById(resumeId);
        if (r.getPersonalInfo() == null)
            throw new ValidationException("Cannot generate DOCX: Personal info is missing.");

        String primary = r.getSettings() != null ? r.getSettings().getPrimaryColor() : "#1E3A8A";

        try (XWPFDocument doc = new XWPFDocument()) {

            // ── Page margins ──────────────────────────────────────────────
            CTSectPr sectPr = doc.getDocument().getBody().addNewSectPr();
            CTPageMar pageMar = sectPr.addNewPgMar();
            pageMar.setTop(BigInteger.valueOf(720));    // 0.5 inch
            pageMar.setBottom(BigInteger.valueOf(720));
            pageMar.setLeft(BigInteger.valueOf(900));   // 0.625 inch
            pageMar.setRight(BigInteger.valueOf(900));

            PersonalInfo pi = r.getPersonalInfo();

            // ── Name ──────────────────────────────────────────────────────
            XWPFParagraph name = doc.createParagraph();
            name.setAlignment(ParagraphAlignment.CENTER);
            name.setSpacingAfter(80);
            XWPFRun nameRun = name.createRun();
            nameRun.setText(pi.getFullName());
            nameRun.setBold(true);
            nameRun.setFontSize(22);
            nameRun.setFontFamily("Calibri");
            nameRun.setColor(primary.replace("#", ""));

            // ── Contact row ───────────────────────────────────────────────
            XWPFParagraph contact = doc.createParagraph();
            contact.setAlignment(ParagraphAlignment.CENTER);
            contact.setSpacingAfter(60);
            addContactRun(contact, buildContactLine(pi), "595959", 10);

            // ── Divider ───────────────────────────────────────────────────
            addBorderParagraph(doc, primary.replace("#",""));

            // ── Summary ───────────────────────────────────────────────────
            if (pi.getSummary() != null && !pi.getSummary().isBlank()) {
                addSectionHeading(doc, "PROFESSIONAL SUMMARY", primary.replace("#",""));
                addBodyText(doc, pi.getSummary());
            }

            // ── Experience ────────────────────────────────────────────────
            if (has(r.getExperiences())) {
                addSectionHeading(doc, "WORK EXPERIENCE", primary.replace("#",""));
                for (Experience e : r.getExperiences()) {
                    addJobEntry(doc, e, primary.replace("#",""));
                }
            }

            // ── Education ─────────────────────────────────────────────────
            if (has(r.getEducations())) {
                addSectionHeading(doc, "EDUCATION", primary.replace("#",""));
                for (Education e : r.getEducations()) {
                    addEduEntry(doc, e, primary.replace("#",""));
                }
            }

            // ── Skills ────────────────────────────────────────────────────
            if (has(r.getSkills())) {
                addSectionHeading(doc, "SKILLS", primary.replace("#",""));
                addSkillsLine(doc, r.getSkills());
            }

            // ── Signature ─────────────────────────────────────────────────
            if (r.getSignature() != null && r.getSignature().getSignatoryName() != null) {
                addBlankLine(doc);
                XWPFParagraph sigPara = doc.createParagraph();
                XWPFRun sigRun = sigPara.createRun();
                sigRun.setText(r.getSignature().getSignatoryName());
                sigRun.setItalic(true);
                sigRun.setFontSize(16);
                sigRun.setFontFamily("Brush Script MT");
                sigRun.setColor(primary.replace("#",""));
                if (r.getSignature().isShowDate() && r.getSignature().getDateLabel() != null) {
                    XWPFParagraph datePara = doc.createParagraph();
                    XWPFRun dateRun = datePara.createRun();
                    dateRun.setText(r.getSignature().getDateLabel());
                    dateRun.setFontSize(9);
                    dateRun.setColor("888888");
                }
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            doc.write(out);
            log.info("DOCX generated — {} bytes", out.size());
            return out.toByteArray();

        } catch (ValidationException ve) {
            throw ve;
        } catch (Exception e) {
            log.error("DOCX generation error: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to generate DOCX.", e);
        }
    }

    // ════════════════════════════════════════════════════════════════════
    //  HELPERS
    // ════════════════════════════════════════════════════════════════════

    private void addSectionHeading(XWPFDocument doc, String text, String hexColor) {
        XWPFParagraph p = doc.createParagraph();
        p.setSpacingBefore(160);
        p.setSpacingAfter(80);
        // Bottom border acts as section divider
        CTPPr ppr = p.getCTP().addNewPPr();
        CTPBdr border = ppr.addNewPBdr();
        CTBorder bottom = border.addNewBottom();
        bottom.setVal(STBorder.SINGLE);
        bottom.setSz(BigInteger.valueOf(6));
        bottom.setColor(hexColor);

        XWPFRun run = p.createRun();
        run.setText(text);
        run.setBold(true);
        run.setFontSize(11);
        run.setFontFamily("Calibri");
        run.setColor(hexColor);
    }

    private void addJobEntry(XWPFDocument doc, Experience e, String color) {
        // Job title + company (bold) | dates (right)
        XWPFParagraph titleLine = doc.createParagraph();
        titleLine.setSpacingAfter(30);
        XWPFRun titleRun = titleLine.createRun();
        titleRun.setText(e.getJobTitle() + " — " + e.getCompany());
        titleRun.setBold(true);
        titleRun.setFontSize(11);
        titleRun.setFontFamily("Calibri");
        titleRun.setColor(color);

        XWPFParagraph dateLine = doc.createParagraph();
        dateLine.setSpacingAfter(40);
        XWPFRun dateRun = dateLine.createRun();
        String end = e.isCurrentlyWorking() ? "Present" : (e.getEndDate() != null ? e.getEndDate() : "");
        dateRun.setText((e.getStartDate() != null ? e.getStartDate() : "") + " – " + end);
        dateRun.setFontSize(9);
        dateRun.setItalic(true);
        dateRun.setColor("777777");

        if (e.getDescription() != null) {
            addBodyText(doc, e.getDescription());
        }
        addBlankLine(doc);
    }

    private void addEduEntry(XWPFDocument doc, Education e, String color) {
        XWPFParagraph p = doc.createParagraph();
        p.setSpacingAfter(40);
        XWPFRun r = p.createRun();
        r.setText(e.getDegree() + " in " + e.getFieldOfStudy() + " — " + e.getSchool());
        r.setBold(true);
        r.setFontSize(11);
        r.setFontFamily("Calibri");
        r.setColor(color);

        XWPFParagraph dateLine = doc.createParagraph();
        dateLine.setSpacingAfter(80);
        XWPFRun dateRun = dateLine.createRun();
        String end = e.isCurrentlyStudying() ? "Present" : String.valueOf(e.getEndYear());
        String gpa = e.getGpa() != null ? "  ·  GPA: " + e.getGpa() : "";
        dateRun.setText(e.getStartYear() + " – " + end + gpa);
        dateRun.setFontSize(9);
        dateRun.setItalic(true);
        dateRun.setColor("777777");
    }

    private void addSkillsLine(XWPFDocument doc, List<Skill> skills) {
        XWPFParagraph p = doc.createParagraph();
        p.setSpacingAfter(60);
        StringBuilder sb = new StringBuilder();
        for (Skill s : skills) {
            if (!sb.isEmpty()) sb.append("  ·  ");
            sb.append(s.getName());
            if (s.getProficiencyLevel() != null)
                sb.append(" (").append(s.getProficiencyLevel().name().toLowerCase()).append(")");
        }
        XWPFRun r = p.createRun();
        r.setText(sb.toString());
        r.setFontSize(10);
        r.setFontFamily("Calibri");
    }

    private void addBodyText(XWPFDocument doc, String text) {
        XWPFParagraph p = doc.createParagraph();
        p.setSpacingAfter(60);
        XWPFRun r = p.createRun();
        r.setText(text);
        r.setFontSize(10);
        r.setFontFamily("Calibri");
        r.setColor("333333");
    }

    private void addBlankLine(XWPFDocument doc) {
        XWPFParagraph p = doc.createParagraph();
        p.setSpacingAfter(40);
    }

    private void addBorderParagraph(XWPFDocument doc, String hexColor) {
        XWPFParagraph p = doc.createParagraph();
        p.setSpacingAfter(100);
        CTPPr ppr = p.getCTP().addNewPPr();
        CTPBdr border = ppr.addNewPBdr();
        CTBorder bottom = border.addNewBottom();
        bottom.setVal(STBorder.SINGLE);
        bottom.setSz(BigInteger.valueOf(12));
        bottom.setColor(hexColor);
    }

    private void addContactRun(XWPFParagraph p, String text, String color, int size) {
        XWPFRun r = p.createRun();
        r.setText(text);
        r.setFontSize(size);
        r.setFontFamily("Calibri");
        r.setColor(color);
    }

    private String buildContactLine(PersonalInfo p) {
        StringBuilder sb = new StringBuilder();
        if (p.getPhone()    != null && !p.getPhone().isBlank())    sb.append(p.getPhone());
        if (p.getEmail()    != null && !p.getEmail().isBlank())    { if (!sb.isEmpty()) sb.append("  ·  "); sb.append(p.getEmail()); }
        if (p.getAddress()  != null && !p.getAddress().isBlank())  { if (!sb.isEmpty()) sb.append("  ·  "); sb.append(p.getAddress()); }
        if (p.getLinkedIn() != null && !p.getLinkedIn().isBlank()) { if (!sb.isEmpty()) sb.append("  ·  "); sb.append(p.getLinkedIn()); }
        if (p.getGithub()   != null && !p.getGithub().isBlank())   { if (!sb.isEmpty()) sb.append("  ·  "); sb.append(p.getGithub()); }
        return sb.toString();
    }

    private boolean has(List<?> list) { return list != null && !list.isEmpty(); }
}
