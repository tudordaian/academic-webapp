import grpc
import jwt
import os

import idm_service_pb2_grpc
import idm_service_pb2
import mysql.connector
import logging
import uuid
import datetime

from mysql.connector import Error
from concurrent import futures
from dotenv import load_dotenv

load_dotenv()   # Incarca variabilele de mediu din .env

IDM_DB_HOST = os.getenv("IDM_DB_HOST")
IDM_DB_PORT = os.getenv("IDM_DB_PORT")
IDM_DB_NAME = os.getenv("IDM_DB_NAME")
IDM_DB_USER = os.getenv("IDM_DB_USER")
IDM_DB_PASSWORD = os.getenv("IDM_DB_PASSWORD")
IDM_SECRET_KEY = os.getenv("IDM_JWT_SECRET_KEY")

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

class IDMServicer(idm_service_pb2_grpc.IDMService):
    def __init__(self, db_config):
        self.db_config = db_config
        self.connection = None
        self.connect_to_db()
        self.blacklist = {}


    def connect_to_db(self):
        try:
            self.connection = mysql.connector.connect(**self.db_config)
            if self.connection.is_connected():
                logger.info("Connected to the database")
        except Error as e:
            logger.error(f"Error connecting to the database: {e}")
            self.connection = None

    def Authenticate(self, request, context):
        email = request.email
        password = request.password
        cursor = None
        if not self.connection or not self.connection.is_connected():
            context.set_code(grpc.StatusCode.UNAVAILABLE)
            context.set_details('Database connection error')
            logger.warning("Database connection error during authentication")
            return idm_service_pb2.AuthResponse(token="")
        try:
            cursor = self.connection.cursor(dictionary=True)
            # Se poate loga cu email-ul complet sau doar partea de inainte de '@'
            cursor.execute("SELECT * FROM users WHERE BINARY email LIKE %s AND BINARY password=%s", (f"%{email}%", password))
            user = cursor.fetchone()
            if user:
                payload = {
                    'iss': 'http://localhost:50051',
                    'sub': user['email'],
                    'exp': datetime.datetime.now(datetime.UTC) + datetime.timedelta(hours=24),
                    'jti': str(uuid.uuid4()),
                    'role': user['role']
                }
                jwt_token = jwt.encode(payload, IDM_SECRET_KEY, algorithm='HS256')
                response = idm_service_pb2.AuthResponse(token=jwt_token)
                logger.info(f"User {email} authenticated successfully")
            else:
                response = idm_service_pb2.AuthResponse(token="invalid credentials")
                logger.warning(f"Invalid credentials for user {email}")
        except Error as e:
            logger.error(f"Database query error during authentication: {e}")
            context.set_code(grpc.StatusCode.INTERNAL)
            context.set_details('Database query error: ' + str(e))
            return idm_service_pb2.AuthResponse(token="")
        finally:
            cursor.close()
        return response

    def ValidateToken(self, request, context):
        token = request.token
        logger.info(f"Received token for validation: {token}")

        if token in self.blacklist:
            is_expired = self.blacklist[token]
            return idm_service_pb2.TokenResponse(
                valid=False,
                expired=(is_expired == 'expired'),
                success=True,
                sub="",
                role=""
            )
        try:
            payload = jwt.decode(token, IDM_SECRET_KEY, algorithms=['HS256'])
            logger.info(f"Decoded token payload: {payload}")
            if payload['exp'] < datetime.datetime.now(datetime.UTC).timestamp():
                self.blacklist[token] = 'expired'
                return idm_service_pb2.TokenResponse(
                    valid=False,
                    expired=True,
                    success=True,
                    sub="",
                    role=""
                )
            return idm_service_pb2.TokenResponse(
                valid=True,
                expired=False,
                success=True,
                sub=payload['sub'],
                role=payload['role']
            )
        except jwt.ExpiredSignatureError:
            self.blacklist[token] = 'expired'
            return idm_service_pb2.TokenResponse(
                valid=False,
                expired=True,
                success=True,
                sub="",
                role=""
            )
        except jwt.InvalidTokenError as e:
            logger.error(f"Invalid token error: {e}")
            self.blacklist[token] = 'invalid'
            return idm_service_pb2.TokenResponse(
                valid=False,
                expired=False,
                success=True,
                sub="",
                role=""
            )
        finally:
            print('BLACKLISTED TOKENS: ')
            for key in list(self.blacklist.keys()):
                print(self.blacklist[key], key)
            print('\n')


    def DestroyToken(self, request, context):
        token = request.token
        self.blacklist[token] = 'destroyed'
        print('BLACKLISTED TOKENS: ')
        for key in list(self.blacklist.keys()):
            print(self.blacklist[key], key)
        print('\n')
        return idm_service_pb2.DestroyResponse(success=True)

    def InsertUser(self, request, context):
        email = request.email
        role = request.role
        password = role
        cursor = None
        if not self.connection or not self.connection.is_connected():
            context.set_code(grpc.StatusCode.UNAVAILABLE)
            context.set_details('Database connection error')
            logger.warning("Database connection error during user insertion")
            return idm_service_pb2.InsertUserResponse(success=False)
        try:
            # Verific daca exista deja un user cu acelasi email
            cursor = self.connection.cursor()
            cursor.execute("SELECT COUNT(*) FROM users WHERE email = %s", (email,))
            if cursor.fetchone()[0] > 0:
                context.set_code(grpc.StatusCode.ALREADY_EXISTS)
                context.set_details('User with this email already exists')
                logger.warning(f"User with email {email} already exists")
                return idm_service_pb2.InsertUserResponse(success=False)

            cursor.execute("INSERT INTO users (email, password, role) VALUES (%s, %s, %s)", (email, password, role))
            self.connection.commit()
            response = idm_service_pb2.InsertUserResponse(success=True)
            logger.info(f"User {email} inserted successfully")
        except Error as e:
            logger.error(f"Database query error during user insertion: {e}")
            context.set_code(grpc.StatusCode.INTERNAL)
            context.set_details('Database query error: ' + str(e))
            response = idm_service_pb2.InsertUserResponse(success=False)
        finally:
            if cursor:
                cursor.close()
        return response

    def DeleteUser(self, request, context):
        email = request.email
        cursor = None
        if not self.connection or not self.connection.is_connected():
            context.set_code(grpc.StatusCode.UNAVAILABLE)
            context.set_details('Database connection error')
            logger.warning("Database connection error during user deletion")
            return idm_service_pb2.DeleteUserResponse(success=False)
        try:
            cursor = self.connection.cursor()
            cursor.execute("DELETE FROM users WHERE email = %s", (email,))
            self.connection.commit()
            response = idm_service_pb2.DeleteUserResponse(success=True)
            logger.info(f"User {email} deleted successfully")
        except Error as e:
            logger.error(f"Database query error during user deletion: {e}")
            context.set_code(grpc.StatusCode.INTERNAL)
            context.set_details('Database query error: ' + str(e))
            response = idm_service_pb2.DeleteUserResponse(success=False)
        finally:
            if cursor:
                cursor.close()
        return response


def serve():
    server = grpc.server(futures.ThreadPoolExecutor(max_workers=10))
    idm_service_pb2_grpc.add_IDMServicer_to_server(IDMServicer(db_config={
        'host': IDM_DB_HOST,
        'port': IDM_DB_PORT,
        'database': IDM_DB_NAME,
        'user': IDM_DB_USER,
        'password': IDM_DB_PASSWORD,
        'collation': 'utf8mb4_bin'
    }), server)
    server.add_insecure_port('[::]:50051')
    server.start()
    logger.info("gRPC server started on port 50051")
    server.wait_for_termination()


if __name__ == '__main__':
    logging.basicConfig()
    serve()