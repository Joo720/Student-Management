<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Student Management System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="container">
    <header class="page-header">
        <div>
            <h1>Student Management System</h1>
            <p class="subtitle">Java Servlet + JSP + HTML + JDBC + PostgreSQL (MVC)</p>
        </div>
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/students?action=new">
            + Add Student
        </a>
    </header>

    <c:if test="${not empty flashSuccess}">
        <div class="alert alert-success">
            <c:out value="${flashSuccess}"/>
        </div>
    </c:if>

    <c:if test="${not empty flashError}">
        <div class="alert alert-error">
            <c:out value="${flashError}"/>
        </div>
    </c:if>

    <section class="card">
        <form class="search-bar" action="${pageContext.request.contextPath}/students" method="get">
            <input type="text"
                   name="q"
                   value="<c:out value='${searchQuery}'/>"
                   placeholder="Search by roll number, name, email, or department...">
            <button type="submit" class="btn btn-secondary">Search</button>
            <c:if test="${not empty searchQuery}">
                <a class="btn btn-link" href="${pageContext.request.contextPath}/students">Clear</a>
            </c:if>
        </form>

        <c:choose>
            <c:when test="${empty students}">
                <div class="empty-state">
                    <p>No students found.</p>
                </div>
            </c:when>
            <c:otherwise>
                <div class="table-wrapper">
                    <table>
                        <thead>
                        <tr>
                            <th>Roll No</th>
                            <th>Full Name</th>
                            <th>Email</th>
                            <th>Department</th>
                            <th>Year</th>
                            <th>GPA</th>
                            <th class="actions-col">Actions</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="student" items="${students}">
                            <tr>
                                <td><span class="badge"><c:out value="${student.rollNumber}"/></span></td>
                                <td><c:out value="${student.fullName}"/></td>
                                <td><c:out value="${student.email}"/></td>
                                <td><c:out value="${student.department}"/></td>
                                <td>Year <c:out value="${student.yearOfStudy}"/></td>
                                <td><c:out value="${student.gpa}"/></td>
                                <td class="actions-cell">
                                    <a class="btn btn-small btn-secondary"
                                       href="${pageContext.request.contextPath}/students?action=edit&id=${student.id}">
                                        Edit
                                    </a>
                                    <form class="inline-form"
                                          action="${pageContext.request.contextPath}/students"
                                          method="post"
                                          onsubmit="return confirm('Delete this student record?');">
                                        <input type="hidden" name="action" value="delete">
                                        <input type="hidden" name="id" value="${student.id}">
                                        <button type="submit" class="btn btn-small btn-danger">Delete</button>
                                    </form>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</div>
</body>
</html>
