<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">

<head>
    <title>${applicationScope.storeInstance.storeName} - Registration</title>
    <%@include file="includes/head.jsp" %>
</head>

<body>
    <header>
        <%@include file="includes/header.jsp" %>
    </header>

    <div class="jumbotron jumbotron-fluid">
        <div class="container">
            <h1 class="display-4">Registration</h1>
            <p class="lead">Join our wide and vibrant community of customers, and find the products you've been looking for.</p>
        </div>
    </div>

    <div class="container">
        <form id="userForm" method="POST">
            <c:if test="${!empty param['invalid'] or !empty requestScope.errors}">
                <h4 style="-webkit-text-fill-color: red">Please fix the highlighted fields</h4>
            </c:if>
            <div class="form-row">
                <div class="form-group col-md-6">
                    <label for="userfirstname">First name</label>
                    <input name="firstname" type="text" class="form-control${!empty requestScope.errors['firstname'] ? ' is-invalid' : ''}" id="userfirstname"  value="${fn:escapeXml(param.firstname)}" required>
                    <c:if test="${!empty requestScope.errors['firstname']}"><div class="invalid-feedback">${fn:escapeXml(requestScope.errors['firstname'])}</div></c:if>
                </div>
                <div class="form-group col-md-6">
                    <label for="userlastname">Last name</label>
                    <input name="lastname" type="text" class="form-control${!empty requestScope.errors['lastname'] ? ' is-invalid' : ''}" id="userlastname" value="${fn:escapeXml(param.lastname)}" required>
                    <c:if test="${!empty requestScope.errors['lastname']}"><div class="invalid-feedback">${fn:escapeXml(requestScope.errors['lastname'])}</div></c:if>
                </div>
            </div>
            <div class="form-row">
                <div class="form-group col-md-6">
                    <label for="useremail">Email</label>
                    <input name="email" type="email" class="form-control${!empty requestScope.errors['email'] ? ' is-invalid' : ''}" id="useremail" value="${fn:escapeXml(param.email)}" required>
                    <c:if test="${!empty requestScope.errors['email']}"><div class="invalid-feedback">${fn:escapeXml(requestScope.errors['email'])}</div></c:if>
                </div>
                <div class="form-group col-md-3">
                    <label for="userpassword">Password</label>
                    <input name="password" type="password" class="form-control${!empty requestScope.errors['password'] ? ' is-invalid' : ''}" id="userpassword"
                           pattern="^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z]).{8,}$" title="Weak Password" required>
                    <c:if test="${!empty requestScope.errors['password']}"><div class="invalid-feedback">${fn:escapeXml(requestScope.errors['password'])}</div></c:if>
                </div>
                <div class="form-group col-md-3">
                    <label for="confirmPassword">Confirm Password</label>
                    <input name="confirmPassword" type="password" class="form-control${!empty requestScope.errors['confirmPassword'] ? ' is-invalid' : ''}"
                           id="confirmPassword" required onblur="validatePassword()">
                    <c:if test="${!empty requestScope.errors['confirmPassword']}"><div class="invalid-feedback">${fn:escapeXml(requestScope.errors['confirmPassword'])}</div></c:if>
                </div>
            </div>
            <div class="form-row">
                <div class="form-group col-md-6">
                    <label for="userphone">Phone number</label>
                    <input name="phone" type="text" class="form-control${!empty requestScope.errors['phone'] ? ' is-invalid' : ''}" id="userphone" placeholder="e.g. +20 100 123 4567" value="${fn:escapeXml(param.phone)}" required>
                    <c:if test="${!empty requestScope.errors['phone']}"><div class="invalid-feedback">${fn:escapeXml(requestScope.errors['phone'])}</div></c:if>
                </div>
                <div class="form-group col-md-6">
                    <label for="userbirthdate">Birth date</label>
                <input name="birthdate" type="date" class="form-control${!empty requestScope.errors['birthdate'] ? ' is-invalid' : ''}" id="userbirthdate" value="${fn:escapeXml(param.birthdate)}" required>
                    <c:if test="${!empty requestScope.errors['birthdate']}"><div class="invalid-feedback">${fn:escapeXml(requestScope.errors['birthdate'])}</div></c:if>
                </div>
            </div>
            <div class="form-row">
                <div class="form-group col-md-6">
                    <label for="usercountry">Country</label>
                    <input name="country" type="text" class="form-control${!empty requestScope.errors['country'] ? ' is-invalid' : ''}" id="usercountry" value="${fn:escapeXml(param.country)}" required>
                    <c:if test="${!empty requestScope.errors['country']}"><div class="invalid-feedback">${fn:escapeXml(requestScope.errors['country'])}</div></c:if>
                </div>
                <div class="form-group col-md-6">
                    <label for="userstate">State</label>
                    <input name="state" type="text" class="form-control${!empty requestScope.errors['state'] ? ' is-invalid' : ''}" id="userstate" value="${fn:escapeXml(param.state)}" required>
                    <c:if test="${!empty requestScope.errors['state']}"><div class="invalid-feedback">${fn:escapeXml(requestScope.errors['state'])}</div></c:if>
                </div>
            </div>
            <div class="form-row">
                <div class="form-group col-md-4">
                    <label for="usercity">City</label>
                    <input name="city" type="text" class="form-control${!empty requestScope.errors['city'] ? ' is-invalid' : ''}" id="usercity" value="${fn:escapeXml(param.city)}" required>
                    <c:if test="${!empty requestScope.errors['city']}"><div class="invalid-feedback">${fn:escapeXml(requestScope.errors['city'])}</div></c:if>
                </div>
                <div class="form-group col-md-4">
                    <label for="userstreet">Street</label>
                    <input name="street" type="text" class="form-control${!empty requestScope.errors['street'] ? ' is-invalid' : ''}" id="userstreet" value="${fn:escapeXml(param.street)}" required>
                    <c:if test="${!empty requestScope.errors['street']}"><div class="invalid-feedback">${fn:escapeXml(requestScope.errors['street'])}</div></c:if>
                </div>
                <div class="form-group col-md-4">
                    <label for="userzipcode">Zip Code</label>
                    <input name="zipcode" type="text" class="form-control${!empty requestScope.errors['zipcode'] ? ' is-invalid' : ''}" id="userzipcode"
                           pattern="^\d{5}(?:[-\s]\d{4})?$" title="invalid zip code" value="${fn:escapeXml(param.zipcode)}" required>
                    <c:if test="${!empty requestScope.errors['zipcode']}"><div class="invalid-feedback">${fn:escapeXml(requestScope.errors['zipcode'])}</div></c:if>
                </div>
            </div>
            
            <button type="submit" class="btn btn-primary">Register</button>
        </form>
    </div>

    <br><br>

    <%@include file="includes/footer.jsp" %>
</body>

<script src="//code.jquery.com/jquery-1.9.1.js"></script>
<script src="//ajax.aspnetcdn.com/ajax/jquery.validate/1.9/jquery.validate.min.js"></script>
<script src="scripts/confirm-password.js"></script>
</html>