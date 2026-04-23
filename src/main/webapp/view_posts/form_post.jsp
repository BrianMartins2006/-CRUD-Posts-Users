<jsp:directive.page contentType="text/html; charset=UTF-8" />
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
<head>
	<meta charset="UTF-8">
	<link rel="stylesheet" href="${pageContext.request.contextPath}/css/bootstrap.min.css">
	<link rel="stylesheet" href="${pageContext.request.contextPath}/css/bootstrap-icons.css">
	<title>Cadastro de Post</title>
</head>
<body>
	<div class="container">
		<div class="row">
			<div class="col-md-3"></div>
			
			<div class="col-md-6">
				<form action="${pageContext.request.contextPath}/posts/save" 
					  method="GET">
					<h1>${post eq null ? "Cadastro" : "Atualização"} de Post</h1>
					
					<div class="mb-3">
						<a class="bi bi-file-text"
				           href="${pageContext.request.contextPath}/posts">Posts</a>
					</div>
					
					<input type="hidden" 
					       name="post_id"
					       value="${post.getId()}"> 
					
					<div class="mb-3">
						<label for="post_content_id" class="form-label">
							Conteúdo
						</label>
						<input type="text" 
						       id="post_content_id"
						       name="post_content"
						       class="form-control"
						       placeholder="Conteúdo"
						       value="${post.getContent()}"
						       required>
					</div>
					
					<div class="mb-3">
						<label for="user_id_id" class="form-label">
							Usuário (Autor do Post)
						</label>
						<select id="user_id_id" name="user_id" class="form-select" required>
							<option value="" disabled ${post eq null ? 'selected' : ''}>Selecione o autor...</option>
							<c:forEach var="u" items="${usuarios}">
								<option value="${u.getId()}" ${post ne null and post.getUser().getId() == u.getId() ? 'selected' : ''}>
									${u.getName()}
								</option>
							</c:forEach>
						</select>
					</div>
					
					<button type="submit" class="btn btn-primary">
						${post eq null ? "Cadastrar" : "Atualizar"}
					</button>
				</form>
			</div>
			
			<div class="col-md-3"></div>
		</div>	
	</div>
</body>
</html>
