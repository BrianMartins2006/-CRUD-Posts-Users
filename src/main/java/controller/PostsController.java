package controller;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.ModelException;
import model.Post;
import model.User;
import model.dao.DAOFactory;
import model.dao.PostDAO;
import model.dao.UserDAO;

@WebServlet(urlPatterns = {"/posts", "/posts/save", "/posts/update", "/posts/delete", "/posts/new"})
public class PostsController extends HttpServlet {
	
	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) 
			throws ServletException, IOException {
		
		String action = req.getRequestURI();
		System.out.println(action);
		
		switch (action) {
		case "/facebook/posts": {
			loadPosts(req);
			
			// Redirecionamento para a página de tratamento
			RequestDispatcher rd = req.getRequestDispatcher("/view_posts/posts.jsp");
			rd.forward(req, resp);
			break;
		}
		case "/facebook/posts/save" : {
			String postIdStr = req.getParameter("post_id");
			if (postIdStr == null || postIdStr.isEmpty()) {
				insertPost(req);
			} else {
				int postId = Integer.parseInt(postIdStr);
				updatePost(req, postId);
			}
			
			resp.sendRedirect("/facebook/posts");
			break;
		}
		case "/facebook/posts/new": {
			
			loadAllUsers(req);
			
			RequestDispatcher rd = 
					req.getRequestDispatcher("/view_posts/form_post.jsp");		
			rd.forward(req, resp);
			break;
		}
		case "/facebook/posts/update": {
			
			loadAllUsers(req);
			loadPost(req);
			
			RequestDispatcher rd = 
					req.getRequestDispatcher("/view_posts/form_post.jsp");		
			rd.forward(req, resp);
			break;
		} case "/facebook/posts/delete": {	
			// Deletar o post
			deletePost(req);
			// Redirecionar para a listagem de posts
			resp.sendRedirect("/facebook/posts");
			break;
		} 
		default:
			throw new IllegalArgumentException("Unexpected value: " + action);
		}
	}
	
	private void loadAllUsers(HttpServletRequest req) {
		UserDAO userDAO = DAOFactory.createDAO(UserDAO.class);
		List<User> usuarios = List.of();
		try {
			usuarios = userDAO.listAll();
		} catch (Exception e) {
			e.printStackTrace();
		}
		req.setAttribute("usuarios", usuarios);
	}

	private void deletePost(HttpServletRequest req) {
		String postIdStr = req.getParameter("postId");
		int postId = Integer.parseInt(postIdStr);
		
		Post post = new Post(postId);
		
		PostDAO postDAO = DAOFactory.createDAO(PostDAO.class);	
		try {
			postDAO.delete(post);
		} catch (ModelException e) {
			// Log no servidor
			e.printStackTrace();
		}
	}
	
	private void loadPost(HttpServletRequest req) {
		String postIdStr = req.getParameter("postId");
		int postId = Integer.parseInt(postIdStr);
		
		PostDAO postDAO = DAOFactory.createDAO(PostDAO.class);
		Post postToBeUpdated = null;
		try {
			postToBeUpdated = postDAO.findById(postId);
		} catch (ModelException e) {
			// Log no servidor
			e.printStackTrace();
		}
		
		// Colocar no contexto da requisição original
		req.setAttribute("post", postToBeUpdated);	
	}
	
	private void updatePost(HttpServletRequest req, int postId){
		Post post = fillPost(req, postId);
		
		// Criar um PostDAO e atualiza o post
		PostDAO postDAO = DAOFactory.createDAO(PostDAO.class);	
		try {
			postDAO.update(post);
		} catch (ModelException e) {
			// Log no servidor
			e.printStackTrace();
		}
	}
	
	private void insertPost(HttpServletRequest req) {
		Post post = fillPost(req, null);
		
		// Criar um PostDAO e persistir o post
		PostDAO postDAO = DAOFactory.createDAO(PostDAO.class);
		try {
			postDAO.save(post);
		} catch (ModelException e) {
			// Log no servidor
			e.printStackTrace();
		}
	}
	
	private void loadPosts(HttpServletRequest req) {
		PostDAO postDAO = DAOFactory.createDAO(PostDAO.class);
		
		List<Post> posts = List.of();
		
		try {
			posts = postDAO.listAll();
		} catch (Exception e) {
			e.printStackTrace(); // Só loga no servidor
		}
		
		// Adiciona a lista de posts na requisição original
		req.setAttribute("posts", posts);
	}
	
	private Post fillPost(HttpServletRequest req, Integer postId) {
		// Recuperar os dados do form
		String content = req.getParameter("post_content");
		String userIdStr = req.getParameter("user_id");
		
		// Criar um Post a partir dos dados do form
		Post post;
		if (postId == null) post = new Post();
		else post = new Post(postId);
		
		post.setContent(content);
		
		if (userIdStr != null && !userIdStr.isEmpty()) {
			User user = new User(Integer.parseInt(userIdStr));
			post.setUser(user);
		}
		
		return post;
	}
}
