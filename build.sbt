ThisBuild / scalaVersion := "3.3.3" // Version LTS de Scala 3, stable et recommandée
ThisBuild / version      := "0.1.0-SNAPSHOT"
ThisBuild / organization := "com.gmazelier"

// 1. Le sous-projet CORE (Logique pure, graphes, algorithmes)
lazy val core = (project in file("core"))
  .settings(
    name := "scala-project-core",
    libraryDependencies ++= Seq(
      // zio-json est requis dans l'énoncé pour l'encodage/décodage
      "dev.zio" %% "zio-json" % "2.0.3",
      // ScalaTest avec le style FlatSpec demandé
      "org.scalatest" %% "scalatest" % "3.2.18" % Test
    )
  )

// 2. Le sous-projet APP (Application interactive ZIO)
lazy val app = (project in file("app"))
  .settings(
    name := "scala-project-app",
    libraryDependencies ++= Seq(
      // ZIO 2 pour l'application asynchrone/interactive
      "dev.zio" %% "zio" % "2.1.1"
    )
  )
  .dependsOn(core) // Essentiel : permet à 'app' d'utiliser le code de 'core'