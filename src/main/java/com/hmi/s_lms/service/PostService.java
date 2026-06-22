package com.hmi.s_lms.service;

import java.util.List;
import java.util.Optional;

import com.hmi.s_lms.entity.Post;

public interface PostService {
	
	Post createPost(Post post);
	
	Post createPostWithMeet(Post post, String accessToken);

    List<Post> getAllPosts();

    Optional<Post> getById(Long id);

    List<Post> getByCourse(Long courseId);
    
    List<Post> getByOrganization(Long orgId);
    
    List<Post> getByTeacherEmailAndOrgSlug(String email, String orgSlug);

    Post updatePost(Post post, Long id);

    Post updatePostWithMeet(Post post, Long id, String accessToken);

    void deletePost(Long id);

}
