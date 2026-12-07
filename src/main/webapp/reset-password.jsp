<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title><c:out value="${applicationScope.storeInstance.storeName}"/> - Reset Password</title>
    <%@include file="includes/head.jsp" %>
    <LINK href="https://maxcdn.bootstrapcdn.com/font-awesome/4.5.0/css/font-awesome.min.css" rel="stylesheet">
    <link href="https://formden.com/static/cdn/bootstrap-iso.css" rel="stylesheet">
</head>
<body>
<header>
    <%@include file="includes/header.jsp" %>
</header>
<c:if test="${!empty requestScope.errorMessage}">
    <p><c:out value="${requestScope.errorMessage}"/></p>
</c:if>
<div class="bootstrap-iso" style="padding-top: 35px">
    <div class="container">
        <div class="row">
            <div class="col-md-4 col-md-offset-4">
                <div class="panel panel-default">
                    <div class="panel-body">
                        <div class="text-center">
                            <h3><i class="fa fa-lock fa-4x"></i></h3>
                            <h2 class="text-center">Choose a new password</h2>
                            <p>At least 8 characters, with a digit, a lowercase and an uppercase letter.</p>
                            <div class="panel-body">
                                <form action="${pageContext.request.contextPath}/resetPassword" role="form"
                                      class="form" method="post">
                                    <div class="form-group">
                                        <input class="form-control" name="password" type="password"
                                               placeholder="new password" required/>
                                    </div>
                                    <div class="form-group">
                                        <input class="form-control" name="confirmPassword" type="password"
                                               placeholder="confirm new password" required/>
                                    </div>
                                    <div class="form-group">
                                        <input class="btn btn-lg btn-primary btn-block" value="Save Password"
                                               type="submit">
                                    </div>
                                    <input type="hidden" name="token" value="<c:out value='${requestScope.token}'/>">
                                </form>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>
<footer>
    <%@include file="includes/footer.jsp" %>
</footer>
</body>
</html>
