package com.demo.testng;

import com.demo.model.PetPackage;
import com.demo.model.User;
import com.demo.service.PackageService;
import com.demo.servlet.PackageServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.IOException;
import java.util.List;

import static org.mockito.Mockito.*;

/**
 * TestNG + Mockito tests for PackageServlet covering BR-PKG-01 and BR-PKG-07.
 */
public class TC08_PackageServletTest {

    private PackageService packageService;
    private PackageServlet servlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        packageService = mock(PackageService.class);
        servlet = new PackageServlet(packageService);
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);

        when(request.getContextPath()).thenReturn("");
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_10: doGet without login redirects to /login")
    public void shouldRedirectToLoginOnGetWhenUnauthenticated() throws ServletException, IOException {
        // Arrange: unauthenticated user (no session)
        when(request.getSession(false)).thenReturn(null);

        // Act
        servlet.doGet(request, response);

        // Assert: BR-PKG-01 redirects to /login and never queries PackageService
        verify(response).sendRedirect("/login");
        verifyNoInteractions(packageService);
    }

    @Test(groups = {"regression"}, description = "TC_NG_11: doGet authenticated with keyword searches packages and forwards")
    public void shouldSearchPackagesWhenAuthenticatedWithKeyword() throws ServletException, IOException {
        // Arrange: authenticated session + keyword parameter
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(new User(1, "admin", "a@b.c", "x", "ADMIN", true));
        when(request.getParameter("keyword")).thenReturn("Mèo");
        List<PetPackage> filtered = List.of(new PetPackage(2, "PK-002", "Spa Mèo", 200_000, 5, "Mèo"));
        when(packageService.search("Mèo")).thenReturn(filtered);
        when(request.getRequestDispatcher("/WEB-INF/views/packages.jsp")).thenReturn(dispatcher);

        // Act
        servlet.doGet(request, response);

        // Assert: search results and keyword are bound and forwarded to packages.jsp
        verify(packageService).search("Mèo");
        verify(request).setAttribute("packages", filtered);
        verify(request).setAttribute("keyword", "Mèo");
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_12: doPost without login must redirect /login without mutating data [Exposes Seeded Bug #2]")
    public void shouldBlockUnauthenticatedPostAndRedirectToLogin() throws ServletException, IOException {
        // Arrange: unauthenticated POST attempt to delete package id=1
        when(request.getSession(false)).thenReturn(null);
        when(request.getParameter("action")).thenReturn("delete");
        when(request.getParameter("id")).thenReturn("1");
        when(request.getRequestDispatcher("/WEB-INF/views/packages.jsp")).thenReturn(dispatcher);

        // Act
        servlet.doPost(request, response);

        // Assert: BR-PKG-01 requires redirect to /login and zero PackageService mutations
        verify(response).sendRedirect("/login");
        verify(packageService, never()).delete(anyInt());
    }
}
