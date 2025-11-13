package guiCrud;

import java.io.Serializable;

/**
 * The Reply class's purpose is to represent a reply made to specific post.
 * It stores details such as the author's name and the content of the reply.
 * 
 * Additionally, this class implements Serializable so that Reply objects
 * can be saved and loaded from files if needed. 
 */

public class Reply implements Serializable{
	
	// Used for serialization compatibility 
	private static final long serialVersionUID = 1L;

	// Instance Variables
	private String author;   //username of the author
	private String content;	// The text content of the reply
	private boolean read; // to track if the reply has been read
	
	/**
	 * Constructor for creating a new Reply object
	 * 
	 * @param author	Author of the reply
	 * @param content	Text of the reply
	 */
	
	public Reply(String author, String content) {

		this.author = author;
		this.content = content;
		this.read = false; 
	}
	
	/**
	 * Gets the author of the reply.
	 * @return author username
	 */
	
	public String getAuthor() {
		return author;
		
	}
	
	/**
	 * Gets the text of the reply.
	 * @return reply content
	 */
	public String getContent() {
		return content;
		
	}
	/**
	 * 
	 * TODO Read a post
	 *
	 * @return default is unread
	 */
	public boolean isRead() {
		return read;
	}
	
	/**
	 * 
	 * TODO mark a post as read if the user reads it
	 *
	 */
	
	public void markAsRead() {
		this.read = true;
	}
	
	public void setRead(boolean read) {
	    this.read = read;
	}
	
	
	/**
	 * Returns a string value of the reply
	 * in the format "author : content".
	 */
	
	@Override
	public String toString() {
		return author + " : " + content;
	}
}