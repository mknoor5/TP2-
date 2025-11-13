package guiCrud;

import org.junit.Test;          
import static org.junit.Assert.*;

import entityClasses.Post;


/** 
 * TP2 Automated Test Cases
 * 
 * This JUnit test class verifies all the key user stories and requirements 
 * for this project related to CRUD functionality along with Search and 
 * Replies functions. 
 * <h2>Requirements Tested</h2>
 * <ul>
 *   <li> Users can create new posts.</li>
 *   <li> Users can update post titles and contents.</li>
 *   <li> Only the author can delete their own posts.</li>
 *   <li> Users can search posts using keywords.</li>
 *   <li> Users can reply to other users’ posts.</li>
 *   <li> Invalid actions such as empty title or reply, wrong user delete
 *        do not modify stored data.</li>
 * </ul>
 * 
 *  * <h2>How Outputs are intepreted</h2>
 * Each test prints a [TEST] message in the console confirming the specific feature
 * passed or failed. A successful test indicates that the feature meets its
 * TP2 functional requirement. 
 * 
 * If a test fails that means a requirement has not been satisfied.
 * 
 * 
 * <p><b>Interpretation Example:</b><br>
 * If "[TEST] Post successfully created." appears in the console, 
 * [TestCase] has been verified successfully.</p>
 * 
 */

public class TestCases {
	
	// Positive Testcases

	
	 /**
     * Verifies that a post with valid inputs are added.
     */
	 @Test
	    public void testAddPost() {			
	    	int initialSize = ControllerCrud.getPosts().size();
	    	ControllerCrud.addPost("First Post", "Hello! This is my first post", "az");
	    	int newSize = ControllerCrud.getPosts().size();
	    	assertEquals(initialSize + 1, newSize);
	    	System.out.println("[TEST] Post successfully created.");
	    }
	 
	 /**
	  * 
	  * Ensures that updating the title of an exiting post works correctly.
	  *
	  */
	 @Test
	 	public void testUpdateTitle() {
		 ControllerCrud.resetPosts();
		 ControllerCrud.addPost("Initial Title", "Intial Content", "pri");
		 Post post = ControllerCrud.getPosts().get(0);
		 ControllerCrud.updatePost(post, "Updated Title", "This is updated post");
		 assertEquals("Updated Title", post.getTitle());
		 System.out.println("[TEST] The post's title is updated successfully.");
	 }

	 /**
	  * 
	  * Ensures that updating the content of an exiting post works correctly.
	  *
	  */
	 @Test
	 	public void testUpdateContent() {
		 ControllerCrud.resetPosts();
		 ControllerCrud.addPost("Initial Title", "Intial Content", "pri");
		 Post post = ControllerCrud.getPosts().get(0);
		 ControllerCrud.updatePost(post, "Updated Title", "This is updated post");
		 assertEquals("This is updated post", post.getContent());
		 System.out.println("[TEST] The post's content is updated successfully.");
	 }
	 
	 /**
	  * Verifies that only the rightful author can delete a post
	  */
	  @Test
	    public void testDeletePostIfOwnerPositive() {
	        ControllerCrud.resetPosts();
	        ControllerCrud.addPost("My Post", "My content", "V");
	        Post post = ControllerCrud.getPosts().get(0);
	        boolean deleted = ControllerCrud.deletePostIfOwner(post, "V");
	        assertTrue(deleted);
	        System.out.println("[TEST] deletePostIfOwner successful for correct owner.");
	    }
	 
	    /**
	     * Searching for a post with a matching keyword
	     * returns a list of that keyword.
	     */
	  @Test
	    public void testSearchPostPositive() {
	        ControllerCrud.resetPosts();
	        ControllerCrud.addPost("Hello Class!", "This is a fun class", "pri");
	        assertFalse(ControllerCrud.searchPosts("Hello").isEmpty());
	        System.out.println("[TEST] Search found the expected post.");
	    }
	  
	    /**
	     * Ensures that a user can successfully add a reply to a post.
	     */
	  @Test
	    public void testAddReplyPositive() {
	        ControllerCrud.resetPosts();
	        ControllerCrud.addPost("Hello Pri", "Please contact the Prof", "az");
	        Post post = ControllerCrud.getPosts().get(0);
	        ControllerCrud.addReply(post, "pri", "Yes! I will");
	        assertEquals(1, post.getReplies().size());
	        assertEquals("pri", post.getReplies().get(0).getAuthor());
	        assertEquals("Yes! I will", post.getReplies().get(0).getContent());
	        System.out.println("[TEST] Reply added successfully.");
	    }

	 
	  // Negative TestCases
	  
	    /**
	     * Searching with a keyword that does not match any post 
	     * returns an empty list.
	     */
	  @Test
	    public void testSearchPostNegative() {
	        ControllerCrud.resetPosts();
	        ControllerCrud.addPost("Welcome to CSE 360", "Learning SWE", "V");
	        assertTrue(ControllerCrud.searchPosts("Math").isEmpty());
	        System.out.println("[TEST] Search correctly returned with no results.");
	    }
	  
	    /**
	     * Adding a post with an empty title does not add anything to the post list.
	     */
	  @Test
	    public void testAddPostEmptyTitle() {
	        ControllerCrud.resetPosts();
	        ControllerCrud.addPost("", "No title post", "az");
	        assertTrue(ControllerCrud.getPosts().isEmpty());
	        System.out.println("[TEST] Empty title! Post cannot be added.");
	    }
	  

	    /**
	     * Ensures that updating a null post does not throw exceptions.
	     */
	  @Test
	    public void testUpdateNullPost() {
	        ControllerCrud.resetPosts();
	        try {
	            ControllerCrud.updatePost(null, "Title", "Content");
	            System.out.println("[TEST] No changes made. Handled null post safely.");
	        } catch (Exception e) {
	            fail("updatePost(null) should not throw exception.");
	        }
	    }
	  
	  	  
	  /**
	   * An user cannot delete a post owned by another user.
	   */	  
	  @Test
	    public void testDeletePostIfOwnerNegative() {
	        ControllerCrud.resetPosts();
	        ControllerCrud.addPost("Not Yours", "Private content", "pri");
	        Post post = ControllerCrud.getPosts().get(0);
	        boolean deleted = ControllerCrud.deletePostIfOwner(post, "az");
	        assertFalse(deleted);
	        System.out.println("[TEST] deletePostIfOwner correctly blocked wrong user.");
	    }
	

	    /**
	     * Adding a blank reply does not add to the reply list
	     */
	  @Test
	    public void testAddReplyEmptyContent() {
	        ControllerCrud.resetPosts();
	        ControllerCrud.addPost("Topic", "Discussion starts", "az");
	        Post post = ControllerCrud.getPosts().get(0);
	        ControllerCrud.addReply(post, "pri", "");
	        assertTrue(post.getReplies().isEmpty());
	        System.out.println("[TEST] Empty reply content correctly prevented adding.");
	    }

}
