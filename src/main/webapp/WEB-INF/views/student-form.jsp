<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:choose><c:when test="${student != null && student.id > 0}">Edit Student</c:when><c:otherwise>Add Student</c:otherwise></c:choose></title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="container container-narrow">
    <header class="page-header">
        <div>
            <h1>
                <c:choose>
                    <c:when test="${student != null && student.id > 0}">Edit Student</c:when>
                    <c:otherwise>Add New Student</c:otherwise>
                </c:choose>
            </h1>
            <p class="subtitle">Fill in the student details below</p>
        </div>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/students">Back to List</a>
    </header>

    <c:if test="${not empty errorMessage}">
        <div class="alert alert-error">
            <c:out value="${errorMessage}"/>
        </div>
    </c:if>

    <section class="card">
        <form class="student-form" action="${pageContext.request.contextPath}/students" method="post">
            <c:if test="${student != null && student.id > 0}">
                <input type="hidden" name="id" value="${student.id}">
            </c:if>

            <div class="form-group">
                <label for="rollNumber">Roll Number</label>
                <input type="text"
                       id="rollNumber"
                       name="rollNumber"
                       maxlength="20"
                       required
                       placeholder="e.g., CS202605"
                       value="<c:out value='${student.rollNumber}'/>">
            </div>

            <div class="form-group">
                <label for="fullName">Full Name</label>
                <input type="text"
                       id="fullName"
                       name="fullName"
                       maxlength="100"
                       required
                       placeholder="e.g., Ananya Verma"
                       value="<c:out value='${student.fullName}'/>">
            </div>

            <div class="form-group">
                <label for="email">Email Address</label>
                <input type="email"
                       id="email"
                       name="email"
                       maxlength="120"
                       required
                       placeholder="e.g., ananya.verma@example.edu"
                       value="<c:out value='${student.email}'/>">
            </div>

            <div class="form-group">
                <label for="department">Department</label>
                <input type="text"
                       id="department"
                       name="department"
                       maxlength="60"
                       required
                       placeholder="e.g., Computer Science"
                       value="<c:out value='${student.department}'/>">
            </div>

            <div class="form-row">
                <div class="form-group">
                    <label for="yearOfStudy">Year of Study (1-4)</label>
                    <select id="yearOfStudy" name="yearOfStudy" required>
                        <option value="">Select year</option>
                        <c:forEach var="yr" begin="1" end="4">
                            <option value="${yr}" <c:if test="${student.yearOfStudy == yr}">selected</c:if>>
                                Year ${yr}
                            </option>
                        </c:forEach>
                    </select>
                </div>

                <div class="form-group">
                    <label for="gpa">GPA (0.00 - 10.00)</label>
                    <input type="number"
                           id="gpa"
                           name="gpa"
                           step="0.01"
                           min="0"
                           max="10"
                           required
                           placeholder="e.g., 8.75"
                           value="<c:out value='${student.gpa}'/>">
                </div>
            </div>

            <div class="form-actions">
                <button type="submit" class="btn btn-primary">
                    <c:choose>
                        <c:when test="${student != null && student.id > 0}">Update Student</c:when>
                        <c:otherwise>Save Student</c:otherwise>
                    </c:choose>
                </button>
                <a class="btn btn-secondary" href="${pageContext.request.contextPath}/students">Cancel</a>
            </div>
        </form>
    </section>
</div>
</body>
</html>
