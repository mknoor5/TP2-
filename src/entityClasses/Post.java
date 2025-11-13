package entityClasses;

import guiCrud.Reply;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;

/******
 * <p> Title: Post Class </p>
 * 
 * <p> Description: This class represents a student's discussion post in the system.
 * It stores information such as post title, content, author, replies and timestamps.
 *Posts can be created, updated, replied to and deleted by users.
 * </p>
 */

public class Post implements Serializable {

	// Serial ID for object serialization 
    private static final long serialVersionUID = 1L;

    // Attributes


    // Title, content and username of posts created
    private String title;
    private String content;
    private String author_username;

    // List of replies under a particular post
    private ArrayList<Reply> replies;
    private String thread; 


    // Track when the post was created, updated
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Shows if the post was deleted
    private boolean deleted;

    // Constructor
    
    /**
     * Constructs a new Post with basic attributes.
     * Defaults the thread to "General".
     *
     * @param title           Post's title
     * @param content         Main text of the post
     * @param author_username Username of the author
     */
    public Post(String title, String content, String author_username) {
        this(title, content, author_username, "General");  // Default thread
    }

/**
 * <p> Method: Post( String title, String content, String author_username) </p>
 * 
 * <p> Description: Contrusts a new Post with basic attributes. </p>
 * 
 * @param title 			Post's title
 * @param content			Main text of the post
 * @param author_username	username of the author
 */
    public Post(String title, String content, String author_username, String thread) {
        this.title = (title != null) ? title.trim() : "";
        this.content = (content != null) ? content.trim() : "";
        this.author_username = (author_username != null && !author_username.trim().isEmpty())
                ? author_username.trim()
                : "Anonymous";

        this.thread = (thread != null && !thread.trim().isEmpty()) ? thread.trim() : "General";

        // Initializing list and timestamps
        new ArrayList<>();
        this.replies = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.deleted = false;
    }

    //  			Getters		

    /**
     * Gets the title of this post.
     *
     * @return the post's title
     */
    public String getTitle() { 
    	return title; 
    	}

    /**
     * Gets the main text of this post.
     *
     * @return the content of the post
     */
    public String getContent() { 
    	return content; 
    	}
    
    public String getThread() {
    	return thread;
    }

    /**
     * Gets the username of the author who created this post.
     *
     * @return the author's username
     */
    public String getauthor_username() { 
    	return author_username; 
    	}

    /**
     * Gets the list of replies with this post.
     *
     * @return an ArrayList of replies
     */
    public ArrayList<Reply> getReplies() { 
    	return replies; 
    	}

    /**
     * Checks whether this post has been marked as deleted.
     *
     * @return {@code true} if deleted, {@code false} otherwise
     */
    public boolean isDeleted() { 
    	return deleted; 
    	}

    /**
     * Retrieves the timestamp of when the post was created.
     *
     * @return the creation timestamp
     */
    public LocalDateTime getCreatedAt() { 
    	return createdAt; 
    	}

    /**
     * Gets the timestamp of the last update made to the post.
     *
     * @return the last update timestamp
     */
    public LocalDateTime getUpdatedAt() { 
    	return updatedAt; 
    	}

    // 				 Setters 	

    /**
     * Updates the title of this post.
     * Also refreshes the {@code updatedAt} timestamp.
     *
     * @param title the new title of the post
     */
    public void setTitle(String title) {
        this.title = title;
        this.updatedAt = LocalDateTime.now();
    }

    // Updates the content and refreshes the timestamp
    public void setContent(String content) {
        this.content = content;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Sets the deletion status of this post.
     * Also refreshes the {@code updatedAt} timestamp.
     *
     * @param deleted {@code true} to mark as deleted, {@code false} otherwise
     */
    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
        this.updatedAt = LocalDateTime.now();
    }

    // 	Functional Methods

    /**
     * Adds a reply to this post.
     * <p>
     * Description: ALlows users to respond to existing post which corresponds
     * to the Student User Story
     * </p>
     *
     * @param author  the username of the person replying
     * @param content the textual content of the reply
     */
    public void addReply(String author, String content) {
        if (content == null || content.trim().isEmpty()) return;
        replies.add(new Reply(author, content));
        this.updatedAt = LocalDateTime.now();
    }

    // Removes a reply when the author deletes their replies. 
    public void removeReply(Reply reply) {
        replies.remove(reply);
        this.updatedAt = LocalDateTime.now();
    }

    /** Counts how many replies are unread */
    public long countUnreadReplies() {
    	int count = 0;
        for (Reply r : replies) {
            if (!r.isRead()) count++;
        }
        return count;
    }
    
    /** Marks all replies as read */
    public void markAllRepliesAsRead() {
        for (Reply r : replies) {
            r.setRead(true);
        }
    }
    
    public void markReplyAsRead(Reply reply) {
        reply.setRead(true);
    }

    
    @Override
    public String toString() {
        return String.format("%s (by %s)", title, author_username);
    }
}
