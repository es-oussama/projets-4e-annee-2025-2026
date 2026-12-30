using System;
using Microsoft.EntityFrameworkCore.Migrations;

#nullable disable

namespace APP_Voyage.Migrations
{
    /// <inheritdoc />
    public partial class InitialIdentityMigration : Migration
    {
        /// <inheritdoc />
        protected override void Up(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.CreateTable(
                name: "Avion",
                columns: table => new
                {
                    Num_Av = table.Column<int>(type: "int", nullable: false),
                    Nom_Av = table.Column<string>(type: "nvarchar(50)", maxLength: 50, nullable: true),
                    Capacite = table.Column<int>(type: "int", nullable: true),
                    Localisation = table.Column<string>(type: "nvarchar(50)", maxLength: 50, nullable: true)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK__Avion__79A9DE20811DAAAB", x => x.Num_Av);
                });

            migrationBuilder.CreateTable(
                name: "Pilote",
                columns: table => new
                {
                    Num_Pil = table.Column<int>(type: "int", nullable: false),
                    Nom_Pil = table.Column<string>(type: "nvarchar(50)", maxLength: 50, nullable: true),
                    Prenom_Pil = table.Column<string>(type: "nvarchar(50)", maxLength: 50, nullable: true),
                    Ville_Domicile = table.Column<string>(type: "nvarchar(50)", maxLength: 50, nullable: true),
                    Num_tel = table.Column<string>(type: "nvarchar(20)", maxLength: 20, nullable: true),
                    Email = table.Column<string>(type: "nvarchar(100)", maxLength: 100, nullable: true),
                    Salaire = table.Column<double>(type: "float", nullable: true)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK__Pilote__E6B5042C4222A093", x => x.Num_Pil);
                });

            migrationBuilder.CreateTable(
                name: "Vol",
                columns: table => new
                {
                    Num_Vol = table.Column<int>(type: "int", nullable: false),
                    Num_Pil = table.Column<int>(type: "int", nullable: true),
                    Num_Av = table.Column<int>(type: "int", nullable: true),
                    Ville_Depart = table.Column<string>(type: "nvarchar(50)", maxLength: 50, nullable: true),
                    Ville_Arrivee = table.Column<string>(type: "nvarchar(50)", maxLength: 50, nullable: true),
                    Date_Depart = table.Column<DateTime>(type: "datetime", nullable: true),
                    Date_Arrivee = table.Column<DateTime>(type: "datetime", nullable: true)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK__Vol__E678DC587BF0245D", x => x.Num_Vol);
                    table.ForeignKey(
                        name: "FK__Vol__Num_Av__3C69FB99",
                        column: x => x.Num_Av,
                        principalTable: "Avion",
                        principalColumn: "Num_Av");
                    table.ForeignKey(
                        name: "FK__Vol__Num_Pil__3B75D760",
                        column: x => x.Num_Pil,
                        principalTable: "Pilote",
                        principalColumn: "Num_Pil");
                });

            migrationBuilder.CreateIndex(
                name: "IX_Vol_Num_Av",
                table: "Vol",
                column: "Num_Av");

            migrationBuilder.CreateIndex(
                name: "IX_Vol_Num_Pil",
                table: "Vol",
                column: "Num_Pil");
        }

        /// <inheritdoc />
        protected override void Down(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.DropTable(
                name: "Vol");

            migrationBuilder.DropTable(
                name: "Avion");

            migrationBuilder.DropTable(
                name: "Pilote");
        }
    }
}
