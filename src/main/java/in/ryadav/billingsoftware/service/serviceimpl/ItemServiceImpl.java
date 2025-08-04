package in.ryadav.billingsoftware.service.serviceimpl;

import in.ryadav.billingsoftware.entity.CategoryEntity;
import in.ryadav.billingsoftware.entity.ItemEntity;
import in.ryadav.billingsoftware.io.ItemRequest;
import in.ryadav.billingsoftware.io.ItemResponse;
import in.ryadav.billingsoftware.repository.CategoryRepo;
import in.ryadav.billingsoftware.repository.ItemsRepository;
import in.ryadav.billingsoftware.service.ItemService;
import in.ryadav.billingsoftware.service.FileUploadService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {

    private final ItemsRepository itemRepo;
    private final FileUploadService fileUploadService;
    private final CategoryRepo categoryRepo;
    @Override
    public ItemResponse add(ItemRequest request, MultipartFile file) {
        String imgUrl=fileUploadService.uploadFile(file);
        ItemEntity newItem=convertToEntity(request);
        CategoryEntity existingCategory=categoryRepo.findByCategoryId(request.getCategoryId())
                .orElseThrow(()->new RuntimeException("category not found:"+request.getCategoryId()));
        newItem.setCategory(existingCategory);
        newItem.setImgUrl(imgUrl);
        return  convertToResponse(newItem);
    }

    private ItemResponse convertToResponse(ItemEntity newItem) {
        return ItemResponse.builder()
                .itemId(newItem.getItemId())
                .name(newItem.getName())
                .description(newItem.getDescription())
                .price(newItem.getPrice())
                .imgUrl(newItem.getImgUrl())
                .categoryName(newItem.getCategory().getName())
                .categoryId(newItem.getCategory().getCategoryId())
                .createdAt(newItem.getCreatedAt())
                .updatedAt(newItem.getUpdatedAt())
                .build();

    }

    private ItemEntity convertToEntity(ItemRequest request) {
        return ItemEntity
                .builder()
                .itemId(UUID.randomUUID().toString())
                .name(request.getName())
                .price(request.getPrice())
                .description(request.getDescription())
                .build();


    }

    @Override
    public List<ItemResponse> fetchItems() {
        return itemRepo.findAll()
                .stream()
                .map(itemEntity -> convertToResponse(itemEntity))
                .collect(Collectors.toList());
    }

    @Override
    public void deleteItem(String itemId) {
           ItemEntity existingItem=  itemRepo.findByItemId(itemId)
                 .orElseThrow(()->new RuntimeException("No item :"+itemId));
           boolean isDeleted=fileUploadService.deleteFile(existingItem.getImgUrl());
           if(isDeleted){
               itemRepo.delete(existingItem);
           }else {
               throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"Unable to delete the item");
           }


    }
}
