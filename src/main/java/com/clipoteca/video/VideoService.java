package com.clipoteca.video;

import com.clipoteca.category.Category;
import com.clipoteca.category.CategoryRepository;
import com.clipoteca.common.CurrentUserService;
import com.clipoteca.user.User;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class VideoService {

    private final VideoRepository videoRepository;
    private final CategoryRepository categoryRepository;
    private final CurrentUserService currentUserService;

    public VideoService(VideoRepository videoRepository, CategoryRepository categoryRepository, CurrentUserService currentUserService) {
        this.videoRepository = videoRepository;
        this.categoryRepository = categoryRepository;
        this.currentUserService = currentUserService;
    }

    public List<VideoResponse> list(UUID categoryId, String q) {
        User user = currentUserService.requireUser();
        return videoRepository.search(user.getId(), categoryId, q)
                .stream()
                .map(VideoResponse::from)
                .toList();
    }

    public VideoResponse create(VideoRequest request) {
        User user = currentUserService.requireUser();

        Category category = categoryRepository.findByIdAndUserId(request.categoryId(), user.getId())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Category not found"));

        String videoId = YoutubeUrlParser.tryExtractVideoId(request.url())
                .orElseThrow(() -> new ResponseStatusException(BAD_REQUEST, "Invalid YouTube URL"));

        String title = request.title();
        if (title == null || title.isBlank()) {
            title = videoId;
        }

        Video v = new Video();
        v.setTitle(title);
        v.setUrl(request.url());
        v.setVideoId(videoId);
        v.setThumbnailUrl("https://i.ytimg.com/vi/" + videoId + "/hqdefault.jpg");
        v.setNote(request.note());
        v.setCategory(category);
        v.setUser(user);

        videoRepository.save(v);
        return VideoResponse.from(v);
    }

    public void delete(UUID id) {
        User user = currentUserService.requireUser();
        Video video = videoRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Video not found"));
        videoRepository.delete(video);
    }
}
