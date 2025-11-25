-- CreateEnum
CREATE TYPE "UserRole" AS ENUM ('USER', 'ADMIN', 'DOCTOR');

-- CreateTable
CREATE TABLE "User" (
    "id" SERIAL NOT NULL,
    "name" TEXT NOT NULL,
    "phone" TEXT,
    "password" TEXT NOT NULL,
    "email" TEXT NOT NULL,
    "role" "UserRole" NOT NULL DEFAULT 'USER',
    "gender" BOOLEAN,
    "createdAt" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT "User_pkey" PRIMARY KEY ("id")
);

-- CreateTable
CREATE TABLE "Prediction" (
    "id" SERIAL NOT NULL,
    "userId" INTEGER NOT NULL,
    "on_thyroxine" BOOLEAN NOT NULL,
    "pregnant" BOOLEAN NOT NULL,
    "thyroid_surgery" BOOLEAN NOT NULL,
    "I131_treatment" BOOLEAN NOT NULL,
    "query_hypothyroid" BOOLEAN NOT NULL,
    "query_hyperthyroid" BOOLEAN NOT NULL,
    "tumor" BOOLEAN NOT NULL,
    "psych" BOOLEAN NOT NULL,
    "tsh_measured" BOOLEAN NOT NULL,
    "tsh" DOUBLE PRECISION,
    "t3_measured" BOOLEAN NOT NULL,
    "t3" DOUBLE PRECISION,
    "tt4_measured" BOOLEAN NOT NULL,
    "tt4" DOUBLE PRECISION,
    "tfi" DOUBLE PRECISION,
    "result" TEXT NOT NULL,
    "createdAt" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT "Prediction_pkey" PRIMARY KEY ("id")
);

-- CreateTable
CREATE TABLE "Information" (
    "id" SERIAL NOT NULL,
    "question" TEXT NOT NULL,
    "answer" TEXT NOT NULL,
    "createdAt" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT "Information_pkey" PRIMARY KEY ("id")
);

-- CreateIndex
CREATE UNIQUE INDEX "User_phone_key" ON "User"("phone");

-- CreateIndex
CREATE UNIQUE INDEX "User_email_key" ON "User"("email");

-- AddForeignKey
ALTER TABLE "Prediction" ADD CONSTRAINT "Prediction_userId_fkey" FOREIGN KEY ("userId") REFERENCES "User"("id") ON DELETE RESTRICT ON UPDATE CASCADE;
