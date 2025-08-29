package org.payroc;

import org.payroc.Helpers.Messages;
import org.payroc.Helpers.Paths;
import org.payroc.Helpers.ServletHelpers;
import org.payroc.Helpers.ServletResponseHelper;
//import org.payroc.Service.AuthenticatedUsersPoolManager;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;

public class ResourceHandlerServlet extends HttpServlet {
    /*
     * @Deprecated
     * private final AuthenticatedUsersPoolManager authenticatedUsers;
     * 
     * @Deprecated
     * public ResourceHandlerServlet(AuthenticatedUsersPoolManager
     * authenticatedUsers) {
     * this.authenticatedUsers = authenticatedUsers;
     * }
     */

    public ResourceHandlerServlet() {
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {

        String folder = req.getParameter("folder"); // Get folder name from request parameter
        String resource = req.getParameter("resource"); // Get summary.json, settlement file, or compressed folder

        /*
         * if (!authenticatedUsers.wasSessionApproved(req))
         * ServletResponseHelper.unauthorizedResponse(resp, Messages.INVALID_SESSION);
         */
        if (folder == null) {
            ServletResponseHelper.badRequestResponse(resp, "folde is a mandatory query parameter.");
        } else if (resource == null || resource.trim().isEmpty()) {
            // this.sendFolderAsZip(resp, folder);
        } else if (resource.equalsIgnoreCase("settlement")) {
            this.sendSettlementFile(resp, folder);
        } else if (resource.equalsIgnoreCase("summary")) {
            this.sendSummaryJson(resp, folder);
        }

    }

    private void sendSettlementFile(HttpServletResponse resp, String folderName) throws IOException {
        File folderFile = new File(Paths.SETTLEMENT_FOLDERS_DIRECTORY + "/" + folderName);
        String filePrefix = this.getFilePrefix(folderName);
        File[] matchingFiles = folderFile.listFiles((dir, name) -> name.startsWith(filePrefix));

        if (matchingFiles != null && matchingFiles.length > 0) {
            sendFile(resp, matchingFiles[0]);
        } else {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            resp.getWriter().println(ServletHelpers.getFileErrorJson(filePrefix));
        }
    }

    private String getFilePrefix(String folderName) {
        if (folderName.contains("FDRC")) {
            return "OMAP.PINDEBIT.SETTLMNT";
        }
        if (folderName.contains("TSYS")) {
            return "B7508CY5";
        }
        return "";
    }

    private void sendSummaryJson(HttpServletResponse resp, String folder) throws IOException {
        String filePath = Paths.SETTLEMENT_FOLDERS_DIRECTORY + "/" + folder + "/summary.json";
        File summaryFile = new File(filePath);

        if (summaryFile.exists() && summaryFile.isFile()) {
            sendFile(resp, summaryFile);
        } else {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            resp.getWriter().println(ServletHelpers.getFileErrorJson(filePath));
        }
    }

    private void sendFile(HttpServletResponse resp, File file) throws IOException {
        try (InputStream targetStream = Files.newInputStream(file.toPath())) {
            resp.setContentType("application/octet-stream");
            resp.setHeader("Content-disposition", "attachment; filename=\"" + file.getName() + "\"");
            resp.setHeader("Access-Control-Expose-Headers", "Content-Disposition");


            byte[] buffer = new byte[1024];
            int bytesRead;

            try (OutputStream out = resp.getOutputStream()) {
                while ((bytesRead = targetStream.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                }
            }
        } catch (IOException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().println(ServletHelpers.getStringErrorJson(
                    "Error while sending the file."));
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {

        String folder = req.getParameter("folder"); // Get folder name from request parameter
        Path path = this.getFolderPath(folder);

        /*
         * if (!authenticatedUsers.wasSessionApproved(req))
         * ServletResponseHelper.unauthorizedResponse(resp, Messages.INVALID_SESSION);
         */
        if (folder == null)
            ServletResponseHelper.badRequestResponse(resp, Messages.MISSING_FOLDER_PARAMETER);
        else if (!Files.exists(path)) {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            resp.getWriter().write(ServletHelpers.getStringErrorJson(folder + " not found."));
        } else
            this.deleteDirectory(resp, path);
    }

    private Path getFolderPath(String folderName) {
        String pathToFolder = Paths.SETTLEMENT_FOLDERS_DIRECTORY + "/" + folderName;
        return java.nio.file.Paths.get(pathToFolder);
    }

    private void deleteDirectory(HttpServletResponse resp, Path path) {
        try {
            // Using Files.walkFileTree to traverse the directory tree
            Files.walkFileTree(path, new SimpleFileVisitor<Path>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                    Files.delete(file); // Delete each file
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
                    if (exc != null) {
                        // Handle exception for the directory visit
                        ServletResponseHelper.exceptionMessage(resp, "Something went wrong while deleting folder.");
                        return FileVisitResult.TERMINATE;
                    }
                    Files.delete(dir); // Delete the directory after all files are deleted
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException e) {
            // Log the exception and respond with an internal server error
            System.err.println("Error during directory deletion: " + e.getMessage());
            ServletResponseHelper.exceptionMessage(resp, "Internal server error during directory deletion.");
        }
        ServletResponseHelper.successResponse(resp, "The folder was deleted.");
    }
}