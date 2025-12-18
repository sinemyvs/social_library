package com.yazlab2.libraryplatform.service;

import com.yazlab2.libraryplatform.dto.ContentInfoDTO;
import com.yazlab2.libraryplatform.dto.CustomListDTO;
import com.yazlab2.libraryplatform.dto.CustomListRequestDTO;
import com.yazlab2.libraryplatform.dto.CustomListItemRequestDTO;
import com.yazlab2.libraryplatform.exception.ResourceNotFoundException;
import com.yazlab2.libraryplatform.model.*;
import com.yazlab2.libraryplatform.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CustomListService {

    private final CustomListRepository customListRepository;
    private final CustomListItemRepository customListItemRepository;
    private final BookRepository bookRepository;
    private final MovieRepository movieRepository;
    private final UserRepository userRepository;

    public CustomListDTO createCustomList(Long userId, CustomListRequestDTO request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        CustomList customList = new CustomList();
        customList.setUser(user);
        customList.setName(request.getName());
        customList.setDescription(request.getDescription());

        customList = customListRepository.save(customList);
        return convertToDTO(customList);
    }

    public List<CustomListDTO> getUserCustomLists(Long userId) {
        List<CustomList> lists = customListRepository.findByUserId(userId);
        return lists.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public CustomListDTO getCustomList(Long listId, Long currentUserId) {
        CustomList customList = customListRepository.findById(listId)
                .orElseThrow(() -> new ResourceNotFoundException("CustomList", listId));
        return convertToDTO(customList);
    }

    public CustomListDTO updateCustomList(Long userId, Long listId, CustomListRequestDTO request) {
        CustomList customList = customListRepository.findById(listId)
                .orElseThrow(() -> new ResourceNotFoundException("CustomList", listId));

        if (!customList.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("You can only update your own custom lists");
        }

        customList.setName(request.getName());
        customList.setDescription(request.getDescription());
        customList = customListRepository.save(customList);

        return convertToDTO(customList);
    }

    public void deleteCustomList(Long userId, Long listId) {
        CustomList customList = customListRepository.findById(listId)
                .orElseThrow(() -> new ResourceNotFoundException("CustomList", listId));

        if (!customList.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("You can only delete your own custom lists");
        }

        customListRepository.delete(customList);
    }

    public void addItemToCustomList(Long userId, Long listId, CustomListItemRequestDTO request) {
        CustomList customList = customListRepository.findById(listId)
                .orElseThrow(() -> new ResourceNotFoundException("CustomList", listId));

        if (!customList.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("You can only add items to your own custom lists");
        }

        // Öğe zaten var mı kontrol et
        boolean exists;
        if ("BOOK".equals(request.getContentType())) {
            exists = customListItemRepository.existsByCustomListIdAndBookId(listId, request.getContentId());
            if (exists) {
                throw new IllegalArgumentException("Book is already in this list");
            }

            Book book = bookRepository.findById(request.getContentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Book", request.getContentId()));

            CustomListItem item = new CustomListItem();
            item.setCustomList(customList);
            item.setBook(book);
            customListItemRepository.save(item);
        } else if ("MOVIE".equals(request.getContentType())) {
            exists = customListItemRepository.existsByCustomListIdAndMovieId(listId, request.getContentId());
            if (exists) {
                throw new IllegalArgumentException("Movie is already in this list");
            }

            Movie movie = movieRepository.findById(request.getContentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Movie", request.getContentId()));

            CustomListItem item = new CustomListItem();
            item.setCustomList(customList);
            item.setMovie(movie);
            customListItemRepository.save(item);
        } else {
            throw new IllegalArgumentException("Invalid content type: " + request.getContentType());
        }
    }

    public void removeItemFromCustomList(Long userId, Long listId, Long itemId) {
        CustomListItem item = customListItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("CustomListItem", itemId));

        if (!item.getCustomList().getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("You can only remove items from your own custom lists");
        }

        if (!item.getCustomList().getId().equals(listId)) {
            throw new IllegalArgumentException("Item does not belong to this list");
        }

        customListItemRepository.delete(item);
    }

    private CustomListDTO convertToDTO(CustomList customList) {
        CustomListDTO dto = new CustomListDTO();
        dto.setId(customList.getId());
        dto.setName(customList.getName());
        dto.setDescription(customList.getDescription());
        dto.setCreatedAt(customList.getCreatedAt() != null 
                ? customList.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : null);

        List<CustomListItem> items = customListItemRepository.findByCustomListId(customList.getId());
        dto.setItemCount(items.size());

        List<ContentInfoDTO> contentItems = items.stream()
                .map(item -> {
                    if (item.getBook() != null) {
                        return new ContentInfoDTO(
                                item.getBook().getId(),
                                item.getBook().getTitle(),
                                item.getBook().getCoverUrl(),
                                "BOOK",
                                item.getBook().getPublishedYear()
                        );
                    } else if (item.getMovie() != null) {
                        return new ContentInfoDTO(
                                item.getMovie().getId(),
                                item.getMovie().getTitle(),
                                item.getMovie().getPosterUrl(),
                                "MOVIE",
                                item.getMovie().getReleaseYear()
                        );
                    }
                    return null;
                })
                .filter(item -> item != null)
                .collect(Collectors.toList());

        dto.setItems(contentItems);
        return dto;
    }
}

