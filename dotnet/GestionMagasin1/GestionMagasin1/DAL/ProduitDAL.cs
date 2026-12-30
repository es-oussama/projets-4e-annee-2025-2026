using System.Collections.Generic;
using System.Configuration;
using System.Data.SqlClient;
using GestionMagasin1.Models;

namespace GestionMagasin1.DAL
{
    public class ProduitDAL
    {
        private readonly string cs = ConfigurationManager
            .ConnectionStrings["GestionMagasinDB"].ConnectionString;

        public List<Produit> GetAll()
        {
            List<Produit> produits = new List<Produit>();

            using (SqlConnection cn = new SqlConnection(cs))
            {
                SqlCommand cmd = new SqlCommand("SELECT * FROM Produits", cn);
                cn.Open();
                SqlDataReader dr = cmd.ExecuteReader();

                while (dr.Read())
                {
                    produits.Add(new Produit
                    {
                        IdProduit = (int)dr["IdProduit"],
                        Nom = dr["Nom"].ToString(),
                        CodeProduit = dr["CodeProduit"].ToString(),
                        Prix = (decimal)dr["Prix"],
                        QuantiteStock = (int)dr["QuantiteStock"],
                        SeuilAlerte = (int)dr["SeuilAlerte"]
                    });
                }
            }

            return produits;
        }

        public Produit GetById(int id)
        {
            Produit p = null;

            using (SqlConnection cn = new SqlConnection(cs))
            {
                SqlCommand cmd = new SqlCommand("SELECT * FROM Produits WHERE IdProduit=@Id", cn);
                cmd.Parameters.AddWithValue("@Id", id);

                cn.Open();
                SqlDataReader dr = cmd.ExecuteReader();

                if (dr.Read())
                {
                    p = new Produit
                    {
                        IdProduit = (int)dr["IdProduit"],
                        Nom = dr["Nom"].ToString(),
                        CodeProduit = dr["CodeProduit"].ToString(),
                        Prix = (decimal)dr["Prix"],
                        QuantiteStock = (int)dr["QuantiteStock"],
                        SeuilAlerte = (int)dr["SeuilAlerte"]
                    };
                }
            }

            return p;
        }

        public void Add(Produit p)
        {
            using (SqlConnection cn = new SqlConnection(cs))
            {
                string sql = @"INSERT INTO Produits
                               (Nom, CodeProduit, Prix, QuantiteStock, SeuilAlerte)
                               VALUES (@Nom, @Code, @Prix, @Stock, @Seuil)";

                SqlCommand cmd = new SqlCommand(sql, cn);
                cmd.Parameters.AddWithValue("@Nom", p.Nom);
                cmd.Parameters.AddWithValue("@Code", p.CodeProduit);
                cmd.Parameters.AddWithValue("@Prix", p.Prix);
                cmd.Parameters.AddWithValue("@Stock", p.QuantiteStock);
                cmd.Parameters.AddWithValue("@Seuil", p.SeuilAlerte);

                cn.Open();
                cmd.ExecuteNonQuery();
            }
        }

        public void Update(Produit p)
        {
            using (SqlConnection cn = new SqlConnection(cs))
            {
                string sql = @"UPDATE Produits
                               SET Nom=@Nom,
                                   CodeProduit=@Code,
                                   Prix=@Prix,
                                   QuantiteStock=@Stock,
                                   SeuilAlerte=@Seuil
                               WHERE IdProduit=@Id";

                SqlCommand cmd = new SqlCommand(sql, cn);
                cmd.Parameters.AddWithValue("@Nom", p.Nom);
                cmd.Parameters.AddWithValue("@Code", p.CodeProduit);
                cmd.Parameters.AddWithValue("@Prix", p.Prix);
                cmd.Parameters.AddWithValue("@Stock", p.QuantiteStock);
                cmd.Parameters.AddWithValue("@Seuil", p.SeuilAlerte);
                cmd.Parameters.AddWithValue("@Id", p.IdProduit);

                cn.Open();
                cmd.ExecuteNonQuery();
            }
        }

        public void Delete(int id)
        {
            using (SqlConnection cn = new SqlConnection(cs))
            {
                SqlCommand cmd = new SqlCommand("DELETE FROM Produits WHERE IdProduit=@Id", cn);
                cmd.Parameters.AddWithValue("@Id", id);

                cn.Open();
                cmd.ExecuteNonQuery();
            }
        }

        // ✅ Used by returns (reintegrate stock)
        public void IncreaseStock(int idProduit, int quantite)
        {
            using (SqlConnection cn = new SqlConnection(cs))
            {
                string sql = @"UPDATE Produits
                               SET QuantiteStock = QuantiteStock + @Qte
                               WHERE IdProduit = @Id";

                SqlCommand cmd = new SqlCommand(sql, cn);
                cmd.Parameters.AddWithValue("@Qte", quantite);
                cmd.Parameters.AddWithValue("@Id", idProduit);

                cn.Open();
                cmd.ExecuteNonQuery();
            }
        }
    }
}
