package com.prescription.backend.controller;

import com.prescription.backend.service.GeminiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@CrossOrigin(origins = "*")
public class PrescriptionController 
{
    @Autowired
    private GeminiService geminiservice;
    
    @PostMapping("/upload")
    public ResponseEntity<String> uploadfile(@RequestParam("image") MultipartFile file)
    {
        long startTime = System.currentTimeMillis();
        System.out.println("========================================");
        System.out.println("Request received at: " + startTime);
        System.out.println("File name: " + file.getOriginalFilename());
        System.out.println("File size: " + file.getSize() + " bytes");
        
        try {
            // Gemini reads the image and returns the structured fields
            String structureddata = geminiservice.readPrescription(file.getBytes(), file.getContentType());

            long totalTime = System.currentTimeMillis() - startTime;
            System.out.println("✓ TOTAL REQUEST TIME: " + totalTime + "ms");
            System.out.println("========================================");
            
            return ResponseEntity.ok(structureddata);
            
        } catch (Exception e) {
            long errorTime = System.currentTimeMillis() - startTime;
            System.err.println("========================================");
            System.err.println("✗ ERROR after " + errorTime + "ms");
            System.err.println("Error message: " + e.getMessage());
            System.err.println("========================================");
            e.printStackTrace();
            return ResponseEntity.status(500).body("{\"error\": \"Internal server error\"}");
        }
    }
    
    @GetMapping("/health")
    public String health() {
        return "Welcome to DocWriting Scan!";
    }
}