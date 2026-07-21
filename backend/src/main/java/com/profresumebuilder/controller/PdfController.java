package com.profresumebuilder.controller;

import com.profresumebuilder.service.DocxService;
import com.profresumebuilder.service.PdfService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/resumes")
public class PdfController {

    private static final Logger log = LoggerFactory.getLogger(PdfController.class);

    private final PdfService  pdfService;
    private final DocxService docxService;

    public PdfController(PdfService pdfService, DocxService docxService) {
        this.pdfService  = pdfService;
        this.docxService = docxService;
    }

    // GET /api/resumes/{id}/pdf — download as PDF
    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable String id) {
        log.info("PDF requested: {}", id);
        byte[] pdf = pdfService.generateResumePdf(id);
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_PDF);
        h.setContentDispositionFormData("attachment", "resume-" + id + ".pdf");
        h.setContentLength(pdf.length);
        return ResponseEntity.ok().headers(h).body(pdf);
    }

    // GET /api/resumes/{id}/docx — download as Word document
    @GetMapping("/{id}/docx")
    public ResponseEntity<byte[]> downloadDocx(@PathVariable String id) {
        log.info("DOCX requested: {}", id);
        byte[] docx = docxService.generateDocx(id);
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.parseMediaType(
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"));
        h.setContentDispositionFormData("attachment", "resume-" + id + ".docx");
        h.setContentLength(docx.length);
        return ResponseEntity.ok().headers(h).body(docx);
    }
}
