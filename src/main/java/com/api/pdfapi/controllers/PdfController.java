package com.api.pdfapi.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.api.pdfapi.entities.PdfEntity;
import com.api.pdfapi.services.PdfService;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@RestController
@RequestMapping("/service/pdfs")
@CrossOrigin(origins = {"http://localhost", "http://127.0.0.1:5500", "http://127.0.0.1:*", "http://localhost:*"})
public class PdfController {

    @Autowired
    private PdfService pdfService;

    @GetMapping("/all")
    public ResponseEntity<List<PdfEntity>> getAllPdfs() {
        return ResponseEntity.ok(pdfService.getAllPdfs());
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchPdfs(@RequestParam String query) {
        List<PdfEntity> results = pdfService.search(query);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<?> downloadPdf(@PathVariable String id) {
        InputStream stream = null;
        String filename = null;
        try {
            stream = pdfService.getPdfStreamById(id);
            filename = pdfService.getPdfFilenameById(id);
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }

        if (stream == null) {
            return ResponseEntity.notFound().build();
        }

        if (filename == null) {
            filename = id + ".pdf";
        }

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
            .contentType(MediaType.APPLICATION_PDF)
            .body(new InputStreamResource(stream));
    }
}
