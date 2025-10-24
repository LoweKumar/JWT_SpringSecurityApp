Video Rental API (JWT auth)

Run:
- configure MySQL settings in application.properties
- mvn clean package
- java -jar target/video-rental-jwt-0.0.1-SNAPSHOT.jar

Endpoints:
- POST /api/auth/register
- POST /api/auth/login  -> returns JWT token
- GET /api/videos
- POST /api/videos (ADMIN)
- PUT  /api/videos/{id} (ADMIN)
- DELETE /api/videos/{id} (ADMIN)
- POST /api/videos/{videoId}/rent (CUSTOMER or ADMIN) - rent video
- POST /api/videos/{videoId}/return - return video

Authentication:
- Send header: Authorization: Bearer <token>
