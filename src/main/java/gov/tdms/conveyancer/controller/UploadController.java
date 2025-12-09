package gov.tdms.conveyancer.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;

@RestController
@RequestMapping("/api/uploads")
public class UploadController {

    @PostMapping
    public ResponseEntity<String> upload(@RequestParam("file") MultipartFile file) {
        // TODO: integrate with real storage (S3, filesystem, etc.)
        // For now, return a placeholder URL using original filename.
        String url = "https://files.example.com/uploads/" + file.getOriginalFilename();
        return ResponseEntity.created(URI.create(url)).body(url);
    }
}
