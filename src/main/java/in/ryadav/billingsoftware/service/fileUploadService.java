package in.ryadav.billingsoftware.service;

import org.springframework.web.multipart.MultipartFile;

public interface fileUploadService {
    String uploadFile(MultipartFile file);
    boolean deleteFile(String imgUrl);
}
