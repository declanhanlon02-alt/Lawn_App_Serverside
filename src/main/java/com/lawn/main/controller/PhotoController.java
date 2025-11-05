package com.lawn.main.controller;


import org.springframework.http.HttpStatus; 
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.lawn.main.dto.PhotoDto;
import com.lawn.main.model.Photo;
import com.lawn.main.model.User;
import com.lawn.main.repository.PhotoRepository;
import com.lawn.main.repository.UserRepository;

import io.jsonwebtoken.Jwt;

import java.io.IOException;
import java.time.LocalDateTime;

import org.springframework.http.HttpHeaders;
import java.util.List;

@RestController
@RequestMapping("/api/customer/photos")
public class PhotoController {

    private final PhotoRepository photoRepo;
	private final UserRepository userRepo;

    public PhotoController(PhotoRepository photoRepo,UserRepository userRepo) {
    	this.photoRepo = photoRepo;
    	this.userRepo = userRepo;
    }
   

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PhotoDto> upload(@RequestPart("file") MultipartFile file,
                                           @AuthenticationPrincipal UserDetails principal)
            throws IOException {

        if (file.isEmpty()) return ResponseEntity.badRequest().build();

        User owner = userRepo.findByUsername(principal.getUsername())  // look-up by principal
                             .orElseThrow();

        Photo photo = new Photo();
        photo.setFilename(file.getOriginalFilename());
        photo.setContentType(file.getContentType());
        photo.setData(file.getBytes());
        photo.setUploadedAt(LocalDateTime.now());
        photo.setUser(owner);

        Photo saved = photoRepo.save(photo);

        return ResponseEntity.ok(
                new PhotoDto(saved.getId(), saved.getFilename(),
                             saved.getContentType(), saved.getUploadedAt()));
    }

  
    @GetMapping
    public List<PhotoDto> list(@AuthenticationPrincipal UserDetails principal) {
        return photoRepo.findAll().stream()
                .filter(p -> p.getUser().getUsername().equals(principal.getUsername()))
                .map(p -> new PhotoDto(p.getId(), p.getFilename(),
                                       p.getContentType(), p.getUploadedAt()))
                .toList();
    }

    // GET /api/customer/photos/{id}  
    @GetMapping("/{photoId}")
    public ResponseEntity<byte[]> download(@PathVariable Integer photoId,
                                           @AuthenticationPrincipal UserDetails principal) {
        return photoRepo.findById(photoId)
                .filter(p -> p.getUser().getUsername().equals(principal.getUsername()))
                .map(p -> ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_DISPOSITION,
                                "inline; filename=\"" + p.getFilename() + "\"")
                        .contentType(MediaType.parseMediaType(p.getContentType()))
                        .body(p.getData()))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }
}

