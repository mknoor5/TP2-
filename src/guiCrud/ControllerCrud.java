package guiCrud;

import entityClasses.Post;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.*;
import java.util.ArrayList;


/**
 * Controller for the simple Post/Reply CRUD system.
 * <p> It handles create, update, delete and reply functionality </p>
 *
 * Posts are persisted to posts.dat using Java serialization.
 * 
 * <p> Methods expected by the GUI include: </p>
 * <ul>
 * 		<li>{@link #addPost(String, String, String)}</li>
 * 		<li>{@link #addReply(Post, String, String)}</li>
 *   	<li>{@link #updatePost(Post, String, String)}</li>
 *  	 <li>{@link #deletePost(Post)}</li>
 *  	 <li>{@link #searchPosts(String)}</li>
 * </ul>
 */
public class ControllerCrud {

   
	// File used for strong serialized posts
	private static final String DATA_FILE = "posts.dat";

    /** Observable list used by JavaFX views for automatic updates */
    private static ObservableList<Post> posts = FXCollections.observableArrayList();

    // load posts once at class initialization
    static {
        loadPosts();
    }

    /** Returns the observable list of all posts.
     * @return  Observable post's list used by the GUI. */
    public static ObservableList<Post> getPosts() {
        return posts;
    }
    
    // Searches for posts and replies consisting of the mentioned keyword
    public static ObservableList<Post> searchPosts(String keyword) {
    	if (keyword == null) keyword ="";
    	final String q = keyword.trim().toLowerCase();
    	
    	// Empty query returns the full, current list
    	if (q.isEmpty()) return posts;
    	
    	ObservableList<Post> results = FXCollections.observableArrayList();
    	
    	for (Post p : posts) {
    		boolean postMatches =
    				(p.getTitle() != null && p.getTitle().toLowerCase().contains(q)) ||
    				(p.getContent() != null && p.getContent().toLowerCase().contains(q));
    		
    		boolean anyReplyMatches = false;
    		
    		//Checl replies if post doesn't match
    		if (!postMatches && p.getReplies() != null) {
    			for (Reply r : p.getReplies()) {
    				String ra = r.getAuthor() == null ? "" : r.getAuthor().toLowerCase();
    				String rc = r.getContent() == null ? "" : r.getContent().toLowerCase();
    				if (ra.contains(q) || rc.contains(q)) {
    					anyReplyMatches = true;
    					break;
    				}
    			}
    		}
    		
    		if (postMatches || anyReplyMatches) {
    			results.add(p);
    		}
    	}
    	return results;
    }

    /**
     * Creates a new post and saves it to the file.
     *
     * @param title           Title of the post
     * @param content         Content of the post
     * @param author_username Username of the post's author
     */
    public static void addPost(String title, String content, String author_username) {
        
    	// basic validation for empty inputs
        if (title == null || title.trim().isEmpty()) {
            System.out.println("[ERROR] Title cannot be empty.");
            return;
        }
        if (content == null || content.trim().isEmpty()) {
            System.out.println("[ERROR] Content cannot be empty.");
            return;
        }
        if (author_username == null || author_username.trim().isEmpty()) {
            author_username = "Guest";
        }

        // Create post and goes on
        Post newPost = new Post(title.trim(), content.trim(), author_username.trim());
        posts.add(newPost);
        savePosts();
        System.out.println("[CREATE] Post added: " + newPost.getTitle() + " by " + newPost.getauthor_username());
    }

    /**
     * Update an existing post's title and content.
     * @param post       The post to update
     * @param newTitle   Updated title
     * @param newContent Updated content
     */
    public static void updatePost(Post post, String newTitle, String newContent) {
        if (post == null) {
            System.out.println("[ERROR] No post selected for update.");
            return;
        }
        if (newTitle == null || newTitle.trim().isEmpty()) {
            System.out.println("[ERROR] New title cannot be empty.");
            return;
        }
        if (newContent == null || newContent.trim().isEmpty()) {
            System.out.println("[ERROR] New content cannot be empty.");
            return;
        }

        post.setTitle(newTitle.trim());
        post.setContent(newContent.trim());
        savePosts();
        System.out.println("[UPDATE] Post updated: " + post.getTitle());
    }

    /**
     * Deletes a post from the list.
     */
    public static void deletePost(Post post) {
        if (post == null) {
            System.out.println("[ERROR] No post selected for deletion.");
            return;
        }
        posts.remove(post);
        savePosts();
        System.out.println("[DELETE] Post removed: " + post.getTitle());
    }
    
    /** 
     * Delete a post only if the current user is its author
     * 
     * @param post            	Post to delete
     * @param currentUserName 	Current logged-in user
     * @return true if deleted successfully; false otherwise
     */
    public static boolean deletePostIfOwner(Post post, String currentUserName) {
    	if (post == null || currentUserName == null) return false;
    	
    	if (!currentUserName.equals(post.getauthor_username())) {
    		System.out.println("[DENIED] User " + currentUserName + "tried to delete someone else's post.");
    		return false;
    	}
    	posts.remove(post);
    	savePosts();
    	System.out.println("[DELETE] Post removed by owner: " + post.getTitle());
    	return true;
    }
    
	/**********
	 * Logs out the user and returns to login page.
	 */
	protected static void performLogout() {
		guiUserLogin.ViewUserLogin.displayUserLogin(ViewCrud.theStage);
	}
	
	// Exists the application
	protected static void performQuit() {
		System.exit(0);
	}

    /**
     * Add a reply to a post and changes are saved.
     * @param post            The post being replied to
     * @param author_username Username of the replier
     * @param replyText       Content of the reply
     */
    public static void addReply(Post post, String author_username, String replyText) {
        if (post == null) {
            System.out.println("[ERROR] No post selected to reply to.");
            return;
        }
        if (replyText == null || replyText.trim().isEmpty()) {
            System.out.println("[ERROR] Reply text cannot be empty.");
            return;
        }
        if (author_username == null || author_username.trim().isEmpty()) {
            author_username = "Guest";
        }

       
        // Generates the reply and it will be add/attached to that particular post
        Reply reply = new Reply(author_username.trim(), replyText.trim());
        post.getReplies().add(reply);
        savePosts();

        System.out.println("[REPLY] Added reply by " + author_username);
    }
    
    /**
     * Deletes a reply if the current user is its author.
     *
     * @param post            The post containing the reply
     * @param reply           The reply to delete
     * @param currentUserName The username of the current user
     * @return true if deletion succeeded; false otherwise
     */
    public static boolean deleteReplyIfOwner(Post post, Reply reply, String currentUserName) {
    	if (post == null || reply == null || currentUserName == null) return false;
    	if (!currentUserName.equals(reply.getAuthor())) return false;
    	boolean removed =post.getReplies().remove(reply);
    	if (removed) savePosts();
    	return removed;
    }

  
    
    // Persistance methods
    
    /**
     * Saves the current list of post to disk through serialization.
     */
    private static void savePosts() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            // Convert ObservableList -> ArrayList for serialization
            ArrayList<Post> list = new ArrayList<>(posts);
            out.writeObject(list);
        } catch (IOException e) {
            System.err.println("[ERROR] Failed to save posts: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Loads posts from disk when the application starts.
     */
    @SuppressWarnings("unchecked")
    private static void loadPosts() {
        File f = new File(DATA_FILE);
        if (!f.exists()) {
            // no data yet; start empty
            posts = FXCollections.observableArrayList();
            return;
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(f))) {
            ArrayList<Post> list = (ArrayList<Post>) in.readObject();
            posts = FXCollections.observableArrayList(list);
            System.out.println("[LOAD] Loaded " + posts.size() + " posts from disk.");
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("[ERROR] Failed to load posts: " + e.getMessage());
            e.printStackTrace();
            posts = FXCollections.observableArrayList(); // fallback
        }
    }
    
    /** For testing only: resets posts in memory without touching the file. */
    protected static void resetPosts() {
        posts.clear();
    }

}